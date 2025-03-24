package dev.apres.scaffolding.config.manager;

import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableMap;
import com.google.re2j.Matcher;
import com.google.re2j.Pattern;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.property.MapPropertyResolver;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.property.PropertyResolver;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.resolver.Resolver;
import dev.apres.scaffolding.util.Loop;

// internal resolver to resolve the configuration when loading it from YAML files.
/* default */ class ConfigPropertyResolver implements Resolver {

  private static final String ENV_PREFIX = "env.";
  private static final String SYSTEM_PREFIX = "system.";

  private final Consumer<String> missing;
  private final Resolver delegate;
  private final Pattern pattern;
  private final Map<String, Object> configAsMap;

  /* default */ ConfigPropertyResolver(Object config, Map<String, Object> configAsMap, Consumer<String> missing) {
    super();
    this.configAsMap = configAsMap;
    this.missing = missing;

    this.pattern = PatternReplacementResolver.VARIABLE_PATTERN;
    this.delegate = new PatternReplacementResolver(pattern, buildReplacements(config, configAsMap));
  }

  @Nonnull
  @Override
  public Object resolve(@Nonnull String value, @Nonnull MissingReference missingReference) {
    Object resolved = delegate.resolve(value, missingReference);
    if (value.equals(resolved)) {
      // if the value wasn't resolved, it could be because it is a reference to a non-primitive property
      // check if it matches the reference pattern
      Matcher matcher = pattern.matcher(value);
      if (matcher.matches()) {
        String key = matcher.group(1);
        resolved = MapPropertyResolver.INSTANCE.get(configAsMap, new Property(key));
        if (resolved == null) {
          missing.accept(value);
          resolved = value;
        } else {
          resolved = resolveObject(resolved);
        }
      }
    }
    return resolved;
  }

  @Nonnull
  @Override
  public Object resolve(@Nonnull String value) {
    // change default behaviour to preserve the reference, rather than fail
    return resolve(value, Resolver.PRESERVE);
  }

  /* default */ Object resolveObject(Object value) {
    Object resolved;
    if (value instanceof String string) {
      resolved = resolve(string);
    } else if (value instanceof Map<?, ?> map) {
      resolved = Loop.map(map, this::resolveObject);
    } else if (value instanceof Iterable<?> iterable) {
      resolved = Loop.map(iterable, this::resolveObject);
    } else {
      // not a string, so it doesn't have any reference, use as-is
      resolved = value;
    }
    return resolved;
  }

  private static UnaryOperator<String> buildReplacements(Object config, Map<String, Object> configAsMap) {
    Map<String, String> replacementMap = buildReplacementMap(configAsMap);
    return key -> resolve(key, config, replacementMap);
  }

  private static Map<String, String> buildReplacementMap(Map<String, Object> config) {
    ImmutableMap.Builder<String, String> replacements = ImmutableMap.builder();
    // add all env variables, with the env prefix
    System.getenv().forEach((key, value) -> replacements.put(ENV_PREFIX + key, value));
    // add all system properties with the system prefix
    for (Object property : System.getProperties().keySet()) {
      String key = String.valueOf(property);
      replacements.put(SYSTEM_PREFIX + key, System.getProperty(key));
    }

    // flatten the properties to easily be able to look up referenced properties
    Map<String, Object> flatProperties = MapPropertyResolver.INSTANCE.flatten(config);
    // and add all primitive types
    // at this point, the config was deserialized into a generic structure, so objects are either maps, lists or simple primitive types
    for (Entry<String, Object> property : flatProperties.entrySet()) {
      Object value = property.getValue();
      if (!(value instanceof Map<?, ?> || value instanceof Iterable<?>)) {
        replacements.put(property.getKey(), String.valueOf(value));
      }
    }

    return replacements.build();
  }

  @SuppressWarnings("PMD.EmptyCatchBlock")
  private static String resolve(String key, Object config, Map<String, String> replacementMap) {
    String value = replacementMap.get(key);
    if (value == null && config != null) {
      try {
        // the property may be computed and not part of the serialized map, check if we can look it up in the config itself
        Object property = PropertyResolver.INSTANCE.get(config, new Property(key));
        if (property != null) {
          value = String.valueOf(property);
        }
      } catch (UnsupportedBranchException e) {
        // no-op
      }
    }
    return value;
  }

}
