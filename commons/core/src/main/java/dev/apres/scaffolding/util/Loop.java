package dev.apres.scaffolding.util;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;

/**
 * Utility for simple map/filter operations on iterables and maps without using Java's stream API, which is much slower than a regular loop.
 *
 * <p>This provides a simple API, similar to the streaming API, but using more efficient regular for loops.
 */
public final class Loop {

  /**
   * Options to control the result of a loop that returns an iterable.
   */
  public enum IterableOption {

    /**
     * Will create a mutable list, rather than the default {@link ImmutableList}.
     */
    MUTABLE,
    /**
     * Will return a set, rather than a list by default.
     */
    SET,
    /**
     * Will use an instance that allows null value, and make it immutable with {@link java.util.Collections#unmodifiableCollection(Collection)}.
     */
    ALLOW_NULL_VALUES

  }

  /**
   * Options to control the result of a loop that returns a map.
   */
  public enum MapOption {

    /**
     * Will create a mutable map, rather than the default {@link ImmutableMap}.
     */
    MUTABLE,
    /**
     * Will use a sorted map to order entries by their key.
     */
    SORTED,
    /**
     * Will use a linked map to preserve the order of entries.
     */
    PRESERVE_ORDER,
    /**
     * Will use a map instance that allows null value, and make it immutable with {@link java.util.Collections#unmodifiableMap(Map)}.
     */
    ALLOW_NULL_VALUES

  }

  private Loop() {
    throw new AssertionError();
  }

  /**
   * Maps the values of the provided iterable using the provided operation.
   *
   * @param elements the elements to loop through
   * @param operation the operation to apply
   * @param <T> the type of the elements
   * @param <R> the type of the result of the operation to apply
   * @param <C> the type of the collection that will be returned
   * @return the list of elements after applying the operation
   */
  @Nonnull
  public static <T, R, C extends Iterable<? extends R>> C map(
      @Nonnull Iterable<? extends T> elements,
      @Nonnull Function<? super T, R> operation
  ) {
    return map(elements, operation, EnumFlags.empty());
  }

  /**
   * Maps the values of the provided iterable using the provided operation.
   *
   * @param elements the elements to loop through
   * @param operation the operation to apply
   * @param options the options to control the resulting iterable
   * @param <T> the type of the elements
   * @param <R> the type of the result of the operation to apply
   * @param <C> the type of the collection that will be returned
   * @return the list of elements after applying the operation
   */
  @Nonnull
  public static <T, R, C extends Iterable<? extends R>> C map(
      @Nonnull Iterable<? extends T> elements,
      @Nonnull Function<? super T, R> operation,
      @Nonnull Flags<? super IterableOption> options
  ) {
    IterableContainer<R, C> builder = iterableContainer(options, Iterables.size(elements));
    for (T element : elements) {
      builder.add(operation.apply(element));
    }
    return builder.elements();
  }

  /**
   * Maps the values of the provided array using the provided operation.
   *
   * @param elements the elements to loop through
   * @param operation the operation to apply
   * @param <T> the type of the elements
   * @param <R> the type of the result of the operation to apply
   * @param <C> the type of the collection that will be returned
   * @return the list of elements after applying the operation
   */
  @Nonnull
  public static <T, R, C extends Iterable<? extends R>> C map(@Nonnull T[] elements, @Nonnull Function<? super T, R> operation) {
    IterableContainer<R, C> builder = iterableContainer(EnumFlags.empty(), elements.length);
    for (T element : elements) {
      builder.add(operation.apply(element));
    }
    return builder.elements();
  }

  /**
   * Filters the elements using the provided filter.
   *
   * @param elements the elements to filter
   * @param filter the filter
   * @param <T> the type of the elements
   * @return the filtered list of elements
   */
  @Nonnull
  public static <T> Iterable<T> filter(@Nonnull Iterable<? extends T> elements, @Nonnull Predicate<? super T> filter) {
    IterableContainer<T, Iterable<T>> builder = iterableContainer(EnumFlags.empty(), Iterables.size(elements));
    for (T element : elements) {
      if (filter.test(element)) {
        builder.add(element);
      }
    }
    return builder.elements();
  }

  /**
   * Maps the values of the provided iterable using the provided operation, then filters the values using the provided predicate.
   *
   * @param elements the elements to loop through
   * @param operation the operation to apply
   * @param filter the filter to apply
   * @param options the options to control the resulting iterable
   * @param <T> the type of the elements
   * @param <R> the type of the result of the operation to apply
   * @param <C> the type of the collection that will be returned
   * @return the list of elements after applying the operation
   */
  @Nonnull
  public static <T, R, C extends Iterable<? extends R>> C mapThenFilter(
      @Nonnull Iterable<? extends T> elements,
      @Nonnull Function<? super T, R> operation,
      @Nonnull Predicate<? super R> filter,
      @Nonnull Flags<? super IterableOption> options
  ) {
    IterableContainer<R, C> builder = iterableContainer(options, Iterables.size(elements));
    for (T element : elements) {
      R value = operation.apply(element);
      if (filter.test(value)) {
        builder.add(value);
      }
    }
    return builder.elements();
  }

  /**
   * Filters the values of the provided iterable using the provided predicate, then maps the values using the provided operation.
   *
   * @param elements the elements to loop through
   * @param filter the filter to apply
   * @param operation the operation to apply
   * @param options the options to control the resulting iterable
   * @param <T> the type of the elements
   * @param <R> the type of the result of the operation to apply
   * @param <C> the type of the collection that will be returned
   * @return the list of elements after applying the operation
   */
  @Nonnull
  public static <T, R, C extends Iterable<? extends R>> C filterThenMap(
      @Nonnull Iterable<? extends T> elements,
      @Nonnull Predicate<? super T> filter,
      @Nonnull Function<? super T, R> operation,
      @Nonnull Flags<? super IterableOption> options
  ) {
    IterableContainer<R, C> builder = iterableContainer(options, Iterables.size(elements));
    for (T element : elements) {
      if (filter.test(element)) {
        builder.add(operation.apply(element));
      }
    }
    return builder.elements();
  }

  /**
   * Maps the values of the provided iterable into a map using the provided operations to compute the key and value of each entry.
   *
   * @param elements the elements to loop through
   * @param key the operation to apply to compute the key of the entry
   * @param value the operation to apply to compute the value of the entry
   * @param <T> the type of the elements
   * @param <K> the type of the keys
   * @param <V> the type of the values
   * @return the map of entries
   */
  @Nonnull
  public static <T, K, V> Map<K, V> mapToMap(
      @Nonnull Iterable<? extends T> elements,
      @Nonnull Function<? super T, ? extends K> key,
      @Nonnull Function<? super T, ? extends V> value
  ) {
    return mapToMap(elements, key, value, EnumFlags.empty());
  }

  /**
   * Maps the values of the provided iterable into a map using the provided operations to compute the key and value of each entry.
   *
   * @param elements the elements to loop through
   * @param key the operation to apply to compute the key of the entry
   * @param value the operation to apply to compute the value of the entry
   * @param options the options to apply to control the resulting map
   * @param <T> the type of the elements
   * @param <K> the type of the keys
   * @param <V> the type of the values
   * @return the map of entries
   */
  @Nonnull
  public static <T, K, V> Map<K, V> mapToMap(
      @Nonnull Iterable<? extends T> elements,
      @Nonnull Function<? super T, ? extends K> key,
      @Nonnull Function<? super T, ? extends V> value,
      @Nonnull Flags<? super MapOption> options
  ) {
    MapContainer<K, V> builder = mapContainer(options, Iterables.size(elements));
    for (T element : elements) {
      builder.put(key.apply(element), value.apply(element));
    }
    return builder.entries();
  }

  /**
   * Maps the values of the provided map using the provided operation.
   *
   * @param entries the entries to loop through
   * @param value the operation to apply on the values
   * @param <T> the type of the values
   * @param <K> the type of the keys
   * @param <V> the type of the resulting values
   * @return the entries after applying the operation
   */
  @Nonnull
  public static <T, K, V> Map<K, V> map(
      @Nonnull Map<K, ? extends T> entries,
      @Nonnull Function<? super T, ? extends V> value
  ) {
    return map(entries, value, EnumFlags.empty());
  }

  /**
   * Maps the values of the provided map using the provided operation.
   *
   * @param entries the entries to loop through
   * @param value the operation to apply on the values
   * @param options the options to apply to control the resulting map
   * @param <T> the type of the values
   * @param <K> the type of the keys
   * @param <V> the type of the resulting values
   * @return the entries after applying the operation
   */
  @Nonnull
  public static <T, K, V> Map<K, V> map(
      @Nonnull Map<K, ? extends T> entries,
      @Nonnull Function<? super T, ? extends V> value,
      @Nonnull Flags<? super MapOption> options
  ) {
    return map(entries, Function.identity(), value, options);
  }

  /**
   * Maps the keys and values of the provided map using the provided operations.
   *
   * @param entries the entries to loop through
   * @param key the operation to apply on the keys
   * @param value the operation to apply on the values
   * @param options the options to apply to control the resulting map
   * @param <T> the type of the keys
   * @param <U> the type of the values
   * @param <K> the type of the resulting keys
   * @param <V> the type of the resulting values
   * @return the entries after applying the operation
   */
  @Nonnull
  public static <T, U, K, V> Map<K, V> map(
      @Nonnull Map<? extends T, ? extends U> entries,
      @Nonnull Function<? super T, ? extends K> key,
      @Nonnull Function<? super U, ? extends V> value,
      @Nonnull Flags<? super MapOption> options
  ) {
    MapContainer<K, V> builder = mapContainer(options, entries.size());
    for (Entry<? extends T, ? extends U> entry : entries.entrySet()) {
      builder.put(key.apply(entry.getKey()), value.apply(entry.getValue()));
    }
    return builder.entries();
  }

  /**
   * Filters the value of the provided map using the provided value filter.
   *
   * @param entries the entries to loop through
   * @param filter the predicate to apply
   * @param <K> the type of the keys
   * @param <V> the type of the values
   * @return the filtered entries
   */
  @Nonnull
  public static <K, V> Map<K, V> filterByValue(
      @Nonnull Map<K, ? extends V> entries,
      @Nonnull Predicate<? super V> filter
  ) {
    return filterByValue(entries, filter, EnumFlags.empty());
  }

  /**
   * Filters the value of the provided map using the provided value filter.
   *
   * @param entries the entries to loop through
   * @param filter the predicate to apply
   * @param options the options to apply to control the resulting map
   * @param <K> the type of the keys
   * @param <V> the type of the values
   * @return the filtered entries
   */
  @Nonnull
  public static <K, V> Map<K, V> filterByValue(
      @Nonnull Map<K, ? extends V> entries,
      @Nonnull Predicate<? super V> filter,
      @Nonnull Flags<? super MapOption> options
  ) {
    MapContainer<K, V> builder = mapContainer(options, entries.size());
    for (Entry<K, ? extends V> entry : entries.entrySet()) {
      V value = entry.getValue();
      if (filter.test(value)) {
        builder.put(entry.getKey(), value);
      }
    }
    return builder.entries();
  }

  /**
   * Filters the value of the provided map using the provided key filter.
   *
   * @param entries the entries to loop through
   * @param filter the predicate to apply
   * @param <K> the type of the keys
   * @param <V> the type of the values
   * @return the filtered entries
   */
  @Nonnull
  public static <K, V> Map<K, V> filterByKey(
      @Nonnull Map<K, ? extends V> entries,
      @Nonnull Predicate<? super K> filter
  ) {
    return filterByKey(entries, filter, EnumFlags.empty());
  }

  /**
   * Filters the value of the provided map using the provided key filter.
   *
   * @param entries the entries to loop through
   * @param filter the predicate to apply
   * @param options the options to apply to control the resulting map
   * @param <K> the type of the keys
   * @param <V> the type of the values
   * @return the filtered entries
   */
  @Nonnull
  public static <K, V> Map<K, V> filterByKey(
      @Nonnull Map<K, ? extends V> entries,
      @Nonnull Predicate<? super K> filter,
      @Nonnull Flags<? super MapOption> options
  ) {
    MapContainer<K, V> builder = mapContainer(options, entries.size());
    for (Entry<K, ? extends V> entry : entries.entrySet()) {
      K key = entry.getKey();
      if (filter.test(key)) {
        builder.put(key, entry.getValue());
      }
    }
    return builder.entries();
  }

  private static <T, C extends Iterable<? extends T>> IterableContainer<T, C> iterableContainer(
      @Nonnull Flags<? super IterableOption> options,
      int size
  ) {
    if (options.has(IterableOption.MUTABLE) || options.has(IterableOption.ALLOW_NULL_VALUES)) {
      return new MutableIterableContainer<>(options, size);
    }
    return new ImmutableIterableContainer<>(options);
  }

  private static <K, V> MapContainer<K, V> mapContainer(@Nonnull Flags<? super MapOption> options, int size) {
    if (options.has(MapOption.MUTABLE) || options.has(MapOption.ALLOW_NULL_VALUES)) {
      return new MutableMapContainer<>(options, size);
    }
    return new ImmutableMapContainer<>(options);
  }

  private interface IterableContainer<T, C extends Iterable<? extends T>> {

    void add(T element);

    C elements();

  }

  private interface MapContainer<K, V> {

    void put(K key, V value);

    Map<K, V> entries();

  }

  private static class ImmutableIterableContainer<T, C extends Iterable<? extends T>> implements IterableContainer<T, C> {

    private final ImmutableCollection.Builder<T> builder;

    /* default */ ImmutableIterableContainer(Flags<? super IterableOption> options) {
      super();
      if (options.has(IterableOption.SET)) {
        builder = ImmutableSet.builder();
      } else {
        builder = ImmutableList.builder();
      }
    }

    @Override
    public void add(T element) {
      builder.add(element);
    }

    @SuppressWarnings("unchecked")
    @Override
    public C elements() {
      return (C) builder.build();
    }

  }

  private static class MutableIterableContainer<T, C extends Iterable<? extends T>> implements IterableContainer<T, C> {

    private final Collection<T> elements;
    private final boolean unmodifiable;
    private final Flags<? super IterableOption> options;

    /* default */ MutableIterableContainer(Flags<? super IterableOption> options, int size) {
      super();
      this.unmodifiable = !options.has(IterableOption.MUTABLE);
      this.options = options;
      if (options.has(IterableOption.SET)) {
        elements = Sets.newHashSetWithExpectedSize(size);
      } else {
        elements = Lists.newArrayListWithCapacity(size);
      }
    }

    @Override
    public void add(T element) {
      elements.add(element);
    }

    @SuppressWarnings("unchecked")
    @Override
    public C elements() {
      if (unmodifiable) {
        if (options.has(IterableOption.SET)) {
          return (C) Collections.unmodifiableSet((Set<T>) elements);
        } else {
          return (C) Collections.unmodifiableList((List<T>) elements);
        }
      }
      return (C) (elements);
    }

  }

  private static class ImmutableMapContainer<K, V> implements MapContainer<K, V> {

    private final ImmutableMap.Builder<K, V> builder;
    private final boolean sort;

    /* default */ ImmutableMapContainer(Flags<? super MapOption> options) {
      super();
      builder = ImmutableMap.builder();
      sort = options.has(MapOption.SORTED);
    }

    @Override
    public void put(K key, V value) {
      builder.put(key, value);
    }

    @Override
    public Map<K, V> entries() {
      if (sort) {
        return ImmutableMap.copyOf(new TreeMap<>(builder.build()));
      }
      return builder.build();
    }

  }

  private static class MutableMapContainer<K, V> implements MapContainer<K, V> {

    private final Map<K, V> map;
    private final boolean unmodifiable;

    /* default */ MutableMapContainer(Flags<? super MapOption> options, int size) {
      super();
      this.unmodifiable = !options.has(MapOption.MUTABLE);
      if (options.has(MapOption.SORTED)) {
        map = new TreeMap<>();
      } else if (options.has(MapOption.PRESERVE_ORDER)) {
        map = Maps.newLinkedHashMapWithExpectedSize(size);
      } else {
        map = Maps.newHashMapWithExpectedSize(size);
      }
    }

    @Override
    public void put(K key, V value) {
      map.put(key, value);
    }

    @Override
    public Map<K, V> entries() {
      return unmodifiable ? Collections.unmodifiableMap(map) : map;
    }

  }

}
