package dev.apres.scaffolding.property;

import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.context.ContextData;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Utility to access the property of a POJO by its name, including nested properties.
 *
 * <p>It is able to do so for 3 types of object:
 * <uL>
 * <li>An object implementing {@link PropertyBasedObject} through the {@link PropertyBasedObject#getTopLevel(String)} and
 * {@link PropertyBasedObject#withTopLevel(String, Object)} methods</li>
 * <li>A {@link Map} where keys are strings, delegating to {@link MapPropertyResolver}</li>
 * <li>An {@link Iterable} where property values within each element is returned</li>
 * </uL>
 *
 * <p>Trying to access a property by name on any other type of object will throw an {@link UnsupportedBranchException}.
 */
public final class PropertyResolver {

  public static final PropertyResolver INSTANCE = new PropertyResolver();

  private PropertyResolver() {
    super();
  }

  /**
   * Retrieves the value of the given property in the object.
   */
  @Nullable
  public <V> V get(@Nonnull Object object, @Nonnull Property property) {
    Object value;
    if (object instanceof PropertyBasedObject<?> propertyObject) {
      value = propertyObject.get(property);
    } else if (object instanceof Map<?, ?> map) {
      value = MapPropertyResolver.INSTANCE.get(Dictionary.reader(map), property);
    } else if (object instanceof Iterable<?> iterable) {
      value = getFromList(iterable, property);
    } else if (object instanceof ContextData context) {
      value = context.get(property.topLevelName());
      if (value != null && !property.isTopLevel()) {
        value = get(value, property.child());
      }
    } else {
      throw unsupported(object);
    }
    return UnsafeCast.cast(value);
  }

  /**
   * Retrieves the value of the given property in the object.
   */
  @Nullable
  public <V> V get(@Nonnull PropertyBasedObject<?> object, @Nonnull Property property) {
    Object value = object.getTopLevel(property.topLevelName());
    if (property.isTopLevel() || value == null) {
      return UnsafeCast.cast(value);
    }
    return get(value, property.child());
  }

  /**
   * Updates the value of the given property in the object.
   */
  @Nonnull
  public <V> V put(@Nonnull V object, @Nonnull Property property, @Nullable Object value) {
    Object newValue;
    if (object instanceof PropertyBasedObject<?> propertyObject) {
      newValue = propertyObject.with(property, value);
    } else if (object instanceof Map<?, ?> map) {
      newValue = MapPropertyResolver.INSTANCE.put(Dictionary.reader(map), property, value);
    } else if (object instanceof Iterable<?> iterable) {
      newValue = putInList(iterable, property, value);
    } else {
      throw unsupported(object);
    }
    return UnsafeCast.castToTypeOf(newValue, object);
  }

  /**
   * Updates the value of the given property in the object.
   */
  @SuppressWarnings({ "unchecked", "PMD.CompareObjectsWithEquals" })
  @Nonnull
  public <T> T put(@Nonnull PropertyBasedObject<T> object, @Nonnull Property property, @Nullable Object value) {
    String name = property.topLevelName();
    Object newValue;
    if (property.isTopLevel()) {
      newValue = value;
    } else {
      Object topValue = object.getTopLevel(name);
      if (topValue == null) {
        topValue = object.create(name);
      }
      newValue = put(topValue, property.child(), value);
    }
    Object existing = object.getTopLevel(name);
    if (existing == newValue) {
      return (T) object;
    }
    return object.withTopLevel(name, newValue);
  }

  /**
   * Creates an {@link UnsupportedBranchException} exception when trying to access an unknown property in an object.
   */
  public UnsupportedBranchException unknown(String name, Class<?> type) {
    return new UnsupportedBranchException(SimpleMessage.of("Unknown property {} in {}", name, type));
  }

  private Object getFromList(Iterable<?> iterable, Property property) {
    Object value = null;
    int n = FlatLists.listElement(property);
    if (n == -1) {
      value = collectElements(iterable, property);
    } else if (Iterables.size(iterable) > n) {
      Object element = Iterables.get(iterable, n);
      if (property.isTopLevel()) {
        value = element;
      } else {
        value = get(element, property.child());
      }
    }
    return value;
  }

  private Iterable<Object> putInList(Iterable<?> iterable, Property property, Object value) {
    Iterable<Object> list;
    int n = FlatLists.listElement(property);
    if (n == -1) {
      list = updateElements(iterable, property, value);
    } else if (Iterables.size(iterable) > n) {
      list = updateElement(iterable, n, property, value);
    } else if (property.isTopLevel() && n == Iterables.size(iterable)) {
      list = ImmutableList.builder()
          .addAll(iterable)
          .add(value)
          .build();
    } else {
      throw new InvalidArgumentException(SimpleMessage.of("Can't update list with new value at position {}: {}", property, value));
    }
    return list;
  }

  private Iterable<Object> collectElements(Iterable<?> iterable, Property property) {
    ImmutableList.Builder<Object> values = ImmutableList.builder();
    for (Object element : iterable) {
      var elementValue = get(element, property);
      values.add(elementValue == null ? Null.INSTANCE : elementValue);
    }
    return values.build();
  }

  private Iterable<Object> updateElements(Iterable<?> iterable, Property property, Object value) {
    ImmutableList.Builder<Object> values = ImmutableList.builder();
    for (Object element : iterable) {
      values.add(put(element, property, value));
    }
    return values.build();
  }

  private Iterable<Object> updateElement(Iterable<?> iterable, int n, Property property, Object value) {
    ImmutableList.Builder<Object> builder = ImmutableList.builder();
    Iterator<?> it = iterable.iterator();
    int index = 0;
    while (it.hasNext()) {
      Object element = it.next();
      if (index == n) {
        if (property.isTopLevel()) {
          builder.add(value);
        } else {
          builder.add(put(element, property.child(), value));
        }
      } else {
        builder.add(element);
      }
      index++;
    }
    return builder.build();
  }

  private UnsupportedBranchException unsupported(Object object) {
    return new UnsupportedBranchException(SimpleMessage.of(
        "Can't access properties by name in {}, it does not implement {}, nor is it a Map or Iterable",
        object.getClass(),
        PropertyBasedObject.class
    ));
  }

}
