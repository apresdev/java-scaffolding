package dev.apres.scaffolding.config.manager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import io.github.classgraph.Resource;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.merge.MergeStrategy;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.ModelNamingResolver;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.yaml.TypeIdentifierPreservingValue;
import dev.apres.scaffolding.type.TypeWrapper;
import dev.apres.scaffolding.util.Loop;
import dev.apres.scaffolding.util.Resources;

/* default */ class ConfigLoader extends LogAwareSingleton {

  private static final String DEFAULT_CONFIGURATION = "config.yaml";
  private static final String CONFIGURATION_PROPERTY = "ast.config";
  private static final String OVERRIDE_PROPERTY = "ast.config.override";
  private static final List<String> DEFAULT_OVERRIDE_PATTERNS = List.of(
      "{}-override{}",
      "{}-local{}",
      "{}-ide{}"
  );
  private static final Splitter OVERRIDE_SPLITTER = Splitter.on(',').trimResults().omitEmptyStrings();

  private final TypeWrapper type;
  private final Serde serde;
  private final Converter converter;
  private final ModelNamingResolver modelNamingResolver;

  /* default */ ConfigLoader(Class<?> type, Serde serde, Converter converter, ModelNamingResolver modelNamingResolver) {
    super();
    this.type = TypeWrapper.of(type);
    this.serde = serde;
    this.converter = converter;
    this.modelNamingResolver = modelNamingResolver;
  }

  /* default */ AppConfig load() {
    // load all the config files
    List<PartialConfig> configs = loadConfig();
    // merge the partial configs into a single map of properties
    Map<String, Object> unresolvedConfig = merge(configs);
    // resolve potential references, ignoring missing references, we will have a chance to resolve again later and maybe find them
    Map<String, Object> resolved = resolve(null, unresolvedConfig, missing -> {});
    // convert the resolved config into the actual Java config object expected
    AppConfig config = converter.convert(resolved, type);
    // the Java config may itself reference properties in default values, or the original configuration might reference values that were not yet
    // available because they are provided by default values in the Java model objects, so re-resolve
    // convert the config back into a map
    // resolve again, this time logging a warning if a reference can't be resolved
    Map<String, Object> javaProperties = converter.convert(config, TypeWrapper.of(Map.class, String.class, Object.class));
    Map<String, Object> fullyResolved = resolve(
        config,
        javaProperties,
        missing -> warn("Can't find property referenced by '{}'. Leaving property unresolved", missing)
    );

    // the config should now be fully resolved, convert it back to the Java model
    config = converter.convert(fullyResolved, type);
    // resolve all inherited configs within the config
    return (AppConfig) new InheritedConfigResolver(converter, modelNamingResolver).resolveInheritedConfigs(config);
  }

  @SuppressWarnings("PMD.CloseResource") // closed by the deserializer
  private List<PartialConfig> loadConfig() {
    // first find the config file to load
    String configFile = System.getProperty(CONFIGURATION_PROPERTY, DEFAULT_CONFIGURATION);
    List<PartialConfig> configs;
    // find the config
    InputStreamSupplier configInputStream = find(configFile, null, false);
    info("Loading configuration from {} at {}", configFile, configInputStream);

    // load it, and recursively find all included config files
    configs = load(configInputStream, new LoopDetector());

    // check if there are override config files
    Iterable<InputStreamSupplier> overrideInputStreams = overrideInputStreams(configFile);

    // load them all, recursively checking for included config files
    for (InputStreamSupplier overrideInputStream : overrideInputStreams) {
      debug("Loading override configuration from {}", overrideInputStream);
      configs.addAll(load(overrideInputStream, new LoopDetector()));
    }
    return configs;
  }

  private Iterable<InputStreamSupplier> overrideInputStreams(String configFile) {
    String overrideConfigProperty = System.getProperty(OVERRIDE_PROPERTY);
    List<String> overrideConfigFiles;
    if (overrideConfigProperty == null || overrideConfigProperty.isBlank()) {
      int lastDot = configFile.lastIndexOf('.');
      String prefix;
      String suffix;
      if (lastDot > 0) {
        prefix = configFile.substring(0, lastDot);
        suffix = configFile.substring(lastDot);
      } else {
        prefix = configFile;
        suffix = "";
      }
      overrideConfigFiles = Loop.map(DEFAULT_OVERRIDE_PATTERNS, pattern -> Messages.format(pattern, prefix, suffix));
    } else {
      overrideConfigFiles = OVERRIDE_SPLITTER.splitToList(overrideConfigProperty);
    }

    return Loop.mapThenFilter(
        overrideConfigFiles,
        file -> find(file, null, true),
        Objects::nonNull,
        EnumFlags.empty()
    );
  }

  private InputStreamSupplier find(String configFile, InputStreamSupplier parent, boolean optional) {
    // first check if the file is available in the classpath
    Optional<Resource> resource = Resources.find(configFile);
    if (resource.isPresent()) {
      return IoSuppliers.from(resource.get());
    }

    // if not, check if it's a file
    Path path = Paths.get(configFile);
    if (Files.exists(path)) {
      return IoSuppliers.input(path);
    }

    // otherwise either fail or return null, if the config file was optional
    if (optional) {
      return null;
    }
    throw new ConfigurationException(
        SimpleMessage.of(
            "Missing configuration file {}{}",
            configFile,
            parent == null ? "" : SimpleMessage.of(", included in {}", parent)
        ));
  }

  private List<PartialConfig> load(InputStreamSupplier configStream, LoopDetector loopDetector) {
    List<PartialConfig> configs = Lists.newArrayList();
    // we can't load directly into the expected configuration, the config may only be partial in any given file,
    // and it may have references to values that would cause deserialization issues (expecting an int, but receiving a string referencing a variable)
    // initially load into a partial config, until it can fully be merged and resolved
    // also make sure to preserve type identifiers expressed as YAML tags, which would otherwise be lost
    var configWithTypeIdentifiers = serde.deserialize(new StreamSerializedInput(configStream), TypeIdentifierPreservingValue.class);
    PartialConfig config = converter.convert(configWithTypeIdentifiers, TypeWrapper.of(PartialConfig.class));
    for (String include : config.includes()) {
      LoopDetector internalLoopDetector = new LoopDetector(loopDetector);
      internalLoopDetector.include(include);
      debug("Loading configuration from {}, included in {}", include, configStream);
      configs.addAll(load(find(include, configStream, false), internalLoopDetector));
    }
    configs.add(config);
    return configs;
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> merge(Iterable<? extends PartialConfig> configs) {
    Object config = Map.of();
    for (PartialConfig partialConfig : configs) {
      config = MergeStrategy.append().merge(config, partialConfig.config());
    }
    return (Map<String, Object>) config;
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> resolve(Object config, Map<String, Object> configAsMap, Consumer<String> missing) {
    return (Map<String, Object>) new ConfigPropertyResolver(config, configAsMap, missing).resolveObject(configAsMap);
  }

}
