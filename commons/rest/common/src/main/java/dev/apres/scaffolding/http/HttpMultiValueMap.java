package dev.apres.scaffolding.http;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.errorprone.annotations.CanIgnoreReturnValue;

public interface HttpMultiValueMap {

  @Nonnull
  Map<String, List<String>> values();

  @Nonnull
  default Optional<String> first(@Nonnull String name) {
    return get(name).stream().findFirst();
  }

  @Nonnull
  default List<String> get(@Nonnull String name) {
    return values().getOrDefault(name, List.of());
  }

  @Nonnull
  default Set<String> names() {
    return values().keySet();
  }

  @SuppressWarnings("unchecked")
  class HttpMultiValueMapBuilder<B extends HttpMultiValueMapBuilder<B>> {

    private final Map<String, List<String>> values = Maps.newHashMap();

    @CanIgnoreReturnValue
    public B put(String name, String value) {
      values.compute(name, (k, v) -> append(v, value));
      return (B) this;
    }

    @CanIgnoreReturnValue
    public B put(Map<String, String> values) {
      values.forEach(this::put);
      return (B) this;
    }

    @CanIgnoreReturnValue
    public B set(String name, List<String> values) {
      this.values.put(name, values);
      return (B) this;
    }

    @CanIgnoreReturnValue
    public B set(Map<String, List<String>> values) {
      this.values.putAll(values);
      return (B) this;
    }

    @SuppressWarnings("PMD.UseConcurrentHashMap")
    protected Map<String, List<String>> build(boolean caseSensitive) {
      Map<String, List<String>> map = caseSensitive ? new TreeMap<>() : new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      map.putAll(values);
      return Collections.unmodifiableMap(map);
    }

    private List<String> append(List<String> values, String value) {
      if (values == null) {
        return Lists.newArrayList(value);
      }
      values.add(value);
      return values;
    }

  }

}
