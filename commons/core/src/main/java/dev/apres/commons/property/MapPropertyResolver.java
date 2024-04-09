package dev.apres.scaffolding.property;

import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.Iterables;

import dev.apres.scaffolding.property.Dictionary.DictionaryBuilder;
import dev.apres.scaffolding.property.Dictionary.DictionaryIterator;
import dev.apres.scaffolding.property.Dictionary.DictionaryReader;
import dev.apres.scaffolding.property.Dictionary.DictionaryWriter;
import dev.apres.scaffolding.util.Loop;

/**
 * Utility to access nested properties in hash maps.
 *
 * <p>The lookup first tries to access the full property name in the map, if it can be found, the value is returned. If not, the value is resoled
 * recursively by first looking up the top level property name, then its children, delegating to {@link PropertyResolver} each time.
 */
public final class MapPropertyResolver {

  private static final FlatOptions DEFAULT_OPTIONS = new FlatOptions(Property.DEFAULT_SEPARATOR, true);

  public static final MapPropertyResolver INSTANCE = new MapPropertyResolver();

  private MapPropertyResolver() {
    super();
  }

  /**
   * Retrieves the value of the property in the map.
   */
  @Nullable
  public Object get(@Nonnull Map<String, Object> map, @Nonnull Property property) {
    return get(Dictionary.reader(map), property);
  }

  /**
   * Updates the value of the property in the map.
   */
  @Nonnull
  public Map<String, Object> put(@Nonnull Map<String, Object> map, @Nonnull Property property, Object value) {
    return put(Dictionary.reader(map), property, value);
  }

  /**
   * Flattens a map where the resulting map only has keys that are nested property name.
   *
   * <p>A map with the following content:
   * <pre>
   *   x:
   *     y:
   *       z: value
   * </pre>
   * Will become:
   * <pre>
   *   x.y.z: value
   * </pre>
   */
  @Nonnull
  public Map<String, Object> flatten(@Nonnull Map<String, Object> map) {
    return flatten(map, DEFAULT_OPTIONS);
  }

  /**
   * Flattens the given map using the provided options.
   *
   * @see #flatten(Map)
   */
  @Nonnull
  public Map<String, Object> flatten(@Nonnull Map<String, Object> map, @Nonnull FlatOptions options) {
    return flatten(Dictionary.reader(map), options).build();
  }

  /**
   * Un-flattens a map where the resulting map only has keys that are top-level property names.
   *
   * <p>A map with the following content:
   * <pre>
   *   x.y.z: value
   * </pre>
   * Will become:
   * <pre>
   *   x:
   *     y:
   *       z: value
   * </pre>
   */
  @Nonnull
  public Map<String, Object> unFlatten(@Nonnull Map<String, Object> map) {
    return unFlatten(map, DEFAULT_OPTIONS);
  }

  /**
   * Un-flattens the given map using the provided options.
   *
   * @see #unFlatten(Map)
   */
  @Nonnull
  public Map<String, Object> unFlatten(@Nonnull Map<String, Object> map, @Nonnull FlatOptions options) {
    return unFlatten(Dictionary.reader(map), options).build();
  }

  /* default */ Object get(DictionaryReader dictionary, Property property) {
    Object value = dictionary.get(property.name());
    if (value != null || property.isTopLevel()) {
      return value;
    }
    Object topLevelValue = dictionary.get(property.topLevelName());
    if (topLevelValue == null) {
      return null;
    }
    return PropertyResolver.INSTANCE.get(topLevelValue, property.child());
  }

  /* default */ Map<String, Object> put(DictionaryIterator dictionary, Property property, Object value) {
    String name = property.topLevelName();
    DictionaryBuilder builder = Dictionary.builder(name);
    dictionary.forEach(builder::put);
    Object existing = builder.excluded();
    Object newValue;
    if (property.isTopLevel()) {
      newValue = value;
    } else if (existing == null) {
      newValue = put(Dictionary.writer(), property.child(), value);
    } else {
      newValue = PropertyResolver.INSTANCE.put(existing, property.child(), value);
    }
    builder.put(name, newValue);
    return builder.build();
  }

  /* default */ void putInDictionary(DictionaryWriter dictionary, Property property, Object value, FlatOptions options) {
    String name = property.topLevelName();
    if (property.isTopLevel()) {
      dictionary.put(name, value);
    } else {
      Property child = property.child();
      if (options.flattenLists()) {
        int n = FlatLists.listElement(child);
        if (n != -1) {
          dictionary.compute(name, existing -> FlatLists.computeListValue(n, property, child.child(), existing, value, options));
          return;
        }
      }
      dictionary.compute(name, existing -> computeValue(child, existing, value, options));
    }
  }

  private DictionaryBuilder flatten(DictionaryReader dictionary, FlatOptions options) {
    DictionaryBuilder builder = Dictionary.builder();
    flatten(builder, null, dictionary, options);
    return builder;
  }

  private void flatten(DictionaryBuilder builder, Property property, Object value, FlatOptions options) {
    if (value instanceof DictionaryIterator dictionary) {
      flattenEntries(builder, property, dictionary, options);
    } else if (value instanceof Map<?, ?> map) {
      flattenEntries(builder, property, Dictionary.reader(map), options);
    } else if (value instanceof PropertyBasedObject<?> properties) {
      flattenEntries(builder, property, properties.entries(), options);
    } else if (value instanceof Iterable<?> iterable && options.flattenLists()) {
      int size = Iterables.size(iterable);
      for (int i = 0; i < size; i++) {
        flatten(builder, property.nest(String.valueOf(i)), Iterables.get(iterable, i), options);
      }
    } else {
      builder.put(property.name(), deeplyImmutable(value));
    }
  }

  private void flattenEntries(DictionaryBuilder builder, Property property, DictionaryIterator dictionary, FlatOptions options) {
    dictionary.forEach((key, value) -> flatten(builder, property(property, key, options), value, options));
  }

  private void flattenEntries(
      DictionaryBuilder builder,
      Property property,
      Iterable<? extends Entry<String, Object>> entries,
      FlatOptions options
  ) {
    for (Entry<String, Object> entry : entries) {
      flatten(builder, property(property, entry.getKey(), options), entry.getValue(), options);
    }
  }

  private DictionaryBuilder unFlatten(DictionaryIterator dictionary, FlatOptions options) {
    DictionaryWriter writer = Dictionary.writer();
    dictionary.forEach((key, value) -> putInDictionary(writer, new Property(key, options.separator()), value, options));
    return deeplyImmutableDictionary(writer);
  }

  private Property property(Property parent, String child, FlatOptions options) {
    return parent == null ? new Property(child, options.separator()) : parent.nest(child);
  }

  private Object computeValue(Property child, Object existing, Object value, FlatOptions options) {
    if (existing == null) {
      DictionaryWriter nested = Dictionary.writer();
      putInDictionary(nested, child, value, options);
      return nested;
    }
    if (existing instanceof DictionaryWriter nested) {
      putInDictionary(nested, child, value, options);
      return nested;
    }
    return PropertyResolver.INSTANCE.put(existing, child, value);
  }

  private Object deeplyImmutable(Object value) {
    Object immutable;
    if (value instanceof DictionaryIterator dictionary) {
      immutable = deeplyImmutableDictionary(dictionary).build();
    } else if (value instanceof Iterable<?> iterable) {
      immutable = Loop.map(iterable, this::deeplyImmutable);
    } else if (value instanceof MapList mapList) {
      immutable = deeplyImmutable(mapList.asList());
    } else {
      immutable = value;
    }
    return immutable;
  }

  private DictionaryBuilder deeplyImmutableDictionary(DictionaryIterator dictionary) {
    DictionaryBuilder builder = Dictionary.builder();
    dictionary.forEach((key, value) -> builder.put(key, deeplyImmutable(value)));
    return builder;
  }

  /**
   * Options controlling how flattening or un-flattening a map occurs.
   *
   * @param separator the separator to use to split or join property names
   * @param flattenLists whether lists should be flattened
   */
  public record FlatOptions(char separator, boolean flattenLists) {

    public FlatOptions(boolean flattenLists) {
      this(Property.DEFAULT_SEPARATOR, flattenLists);
    }

  }

}
