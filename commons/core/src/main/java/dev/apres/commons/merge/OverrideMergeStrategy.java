package dev.apres.scaffolding.merge;

import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;

import com.google.common.collect.Maps;

/* default */ final class OverrideMergeStrategy implements MergeStrategy {

  /* default */ static final MergeStrategy INSTANCE = new OverrideMergeStrategy();

  private OverrideMergeStrategy() {
    super();
  }

  @Nullable
  @Override
  public Object merge(@Nullable Object base, @Nullable Object override) {
    if (base instanceof Map<?, ?> baseMap && override instanceof Map<?, ?> overrideMap) {
      return mergeMaps(baseMap, overrideMap);
    }
    return override;
  }

  private Map<?, ?> mergeMaps(Map<?, ?> base, Map<?, ?> override) {
    Map<Object, Object> merged = Maps.newLinkedHashMap(base);
    for (Entry<?, ?> entry : override.entrySet()) {
      Object key = entry.getKey();
      Object baseValue = base.get(key);
      Object overrideValue = entry.getValue();
      merged.put(key, merge(baseValue, overrideValue));
    }
    return Map.copyOf(merged);
  }

}
