package dev.apres.scaffolding.property;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Provides access to properties of a model object by their name.
 *
 * <p>Property names can be nested to access properties of nested objects.
 *
 * @param <T> the type of the model object
 * @see Property
 */
public interface PropertyBasedObject<T> {

  /**
   * Retrieves the value of the given field, known to be a top-level field name directly available in this object.
   */
  @Nullable
  <V> V getTopLevel(@Nonnull String name);

  /**
   * Updates the value of the given field, known to be a top-level field name directly available in this object.
   */
  @Nonnull
  <V> T withTopLevel(@Nonnull String name, @Nullable V value);

  /**
   * Set of known properties available in this object.
   */
  @Nonnull
  Set<String> propertyNames();

  /**
   * Retrieves the value of the given property in this object.
   */
  @Nullable
  default <V> V get(@Nonnull Property property) {
    return PropertyResolver.INSTANCE.get(this, property);
  }

  /**
   * Updates the value of the given property in this object.
   */
  @Nonnull
  default <V> T with(@Nonnull Property property, @Nullable V value) {
    return PropertyResolver.INSTANCE.put(this, property, value);
  }

  /**
   * Retrieves the value of the property with the given name in this object.
   */
  @Nullable
  default <V> V get(@Nonnull String name) {
    return get(new Property(name));
  }

  /**
   * Updates the value of the property with the given name in this object.
   */
  @Nonnull
  default <V> T with(@Nonnull String name, @Nullable V value) {
    return with(new Property(name), value);
  }

  /**
   * Set of known property names available in this object, including their aliases.
   */
  @Nonnull
  default Set<String> propertyNamesAndAliases() {
    return propertyNames();
  }

  /**
   * Set of known property names, whose value can be updated.
   */
  @Nonnull
  default Set<String> writablePropertyNames() {
    return propertyNames();
  }

  /**
   * Provides the non-null values in the object as a list of entries where the key is the name of the property.
   */
  @Nonnull
  default Iterable<Entry<String, Object>> entries() {
    ImmutableList.Builder<Entry<String, Object>> entries = ImmutableList.builder();
    for (String name : propertyNames()) {
      Object value = get(name);
      if (value != null) {
        entries.add(new SimpleImmutableEntry<>(name, value));
      }
    }
    return entries.build();
  }

  /**
   * Creates a new instance of the property with the given name.
   */
  @Nonnull
  default <V> V create(String name) {
    throw new UnsupportedBranchException(SimpleMessage.of("{} doesn't supports the creation of new instances for {}", getClass(), name));
  }

}
