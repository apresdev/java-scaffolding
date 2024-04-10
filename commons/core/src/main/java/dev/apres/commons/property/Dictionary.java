package dev.apres.scaffolding.property;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;

// internal utility around a hash map, to avoid unsafe casts
// we do a lot of 'object instanceof Map' check, where we expect keys to be string, but we can't safely cast to Map<String, ?>
// by separating the read-only from write methods from the interface, this allows us to do it safely
/* default */ final class Dictionary {

  private Dictionary() {
    throw new AssertionError();
  }

  /* default */ static DictionaryReader reader(Map<?, ?> map) {
    return new DictionaryReader(map);
  }

  /* default */ static DictionaryWriter writer() {
    return new DictionaryWriter();
  }

  /* default */ static DictionaryBuilder builder() {
    return new DictionaryBuilder(null);
  }

  /* default */ static DictionaryBuilder builder(String exclude) {
    return new DictionaryBuilder(exclude);
  }

  @FunctionalInterface
  /* default */ interface DictionaryIterator {

    void forEach(BiConsumer<String, Object> action);

  }

  /* default */ static final class DictionaryReader implements DictionaryIterator {

    private final Map<?, ?> map;

    private DictionaryReader(Map<?, ?> map) {
      super();
      this.map = map;
    }

    @Override
    public void forEach(BiConsumer<String, Object> action) {
      for (Entry<?, ?> entry : map.entrySet()) {
        action.accept(UnsafeCast.cast(entry.getKey(), String.class), entry.getValue());
      }
    }

    /* default */ Object get(String key) {
      return map.get(key);
    }

  }

  /* default */ static class DictionaryBuilder {

    private final ImmutableMap.Builder<String, Object> builder = ImmutableMap.builder();
    private Optional<String> exclude;
    private Object excluded;

    /* default */ DictionaryBuilder(String exclude) {
      super();
      this.exclude = Optional.ofNullable(exclude);
    }

    /* default */ void put(String key, Object value) {
      if (exclude.map(e -> e.equals(key)).orElse(false)) {
        excluded = value;
      } else {
        builder.put(key, value);
      }
    }

    /* default */ Map<String, Object> build() {
      return builder.build();
    }

    /* default */ Object excluded() {
      this.exclude = Optional.empty();
      return excluded;
    }

  }

  /* default */ static final class DictionaryWriter implements DictionaryIterator {

    private final Map<String, Object> map = Maps.newLinkedHashMap();

    @Override
    public void forEach(BiConsumer<String, Object> action) {
      for (Entry<String, Object> entry : map.entrySet()) {
        action.accept(entry.getKey(), entry.getValue());
      }
    }

    /* default */ void put(String key, Object value) {
      map.put(key, value);
    }

    /* default */ void compute(String key, Function<Object, Object> mapOperation) {
      map.compute(key, (k, v) -> mapOperation.apply(v));
    }

  }

}
