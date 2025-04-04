package dev.apres.scaffolding.config.manager;

import java.util.Map;
import java.util.Map.Entry;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.config.common.InheritedConfig;
import dev.apres.scaffolding.merge.MergeStrategy;
import dev.apres.scaffolding.model.ModelNamingResolver;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.type.TypeWrapper;

/* default */ class InheritedConfigResolver {

  private final Converter converter;
  private final ModelNamingResolver modelNamingResolver;

  /* default */ InheritedConfigResolver(Converter converter, ModelNamingResolver modelNamingResolver) {
    super();
    this.converter = converter;
    this.modelNamingResolver = modelNamingResolver;
  }

  /* default */ Config resolveInheritedConfigs(Config config) {
    Config resolved = config;
    for (String property : config.writablePropertyNames()) {
      Object value = config.get(property);
      if (value instanceof Config nested) {
        Config resolvedNested = resolveInheritedConfigs(nested);
        resolved = resolved.with(property, resolvedNested);
      }
    }
    if (resolved instanceof InheritedConfig<?> inheritedConfig) {
      resolved = resolveInheritedConfig(inheritedConfig);
    }
    return resolved;
  }

  private <C extends InheritedConfig<C>> InheritedConfig<C> resolveInheritedConfig(InheritedConfig<? extends C> config) {
    TypeWrapper type = TypeWrapper.of(modelNamingResolver.modelBaseClass(config.getClass()).orElse(config.getClass()));
    Map<String, Object> parent = Maps.newHashMap();
    InheritedConfig<C> withoutNested = config.withNested(Map.of());
    withoutNested.entries().forEach(e -> parent.put(e.getKey(), e.getValue()));
    ImmutableMap.Builder<String, C> children = ImmutableMap.builder();
    for (Entry<String, Object> child : config.nested().entrySet()) {
      Object childConfig = MergeStrategy.append().merge(parent, child.getValue());
      children.put(child.getKey(), converter.convert(childConfig, type));
    }
    return withoutNested.withChildren(children.build());
  }

}
