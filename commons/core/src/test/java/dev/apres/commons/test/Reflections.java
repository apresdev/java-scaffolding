package dev.apres.scaffolding.test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

@SuppressWarnings({ "PMD.UseVarargs", "PMD.NullAssignment", "unchecked" })
public final class Reflections {

  private static final Class<?>[] EMPTY_CLASS_ARRAY = new Class<?>[0];
  private static final Object[] EMPTY_OBJECT_ARRAY = new Object[0];

  private Reflections() {
    throw new AssertionError();
  }

  /**
   * Gets the field with the given name from the object.
   */
  public static <T> T getField(Object object, String name) throws Exception {
    return (T) findFieldWithName(object.getClass(), name).get(object);
  }

  /**
   * Gets the field of the given type (assuming there is only one) from the object.
   */
  public static <T> T getField(Object object, Class<?> fieldType) throws Exception {
    return (T) findFieldOfType(object.getClass(), fieldType, true).get(object);
  }

  /**
   * Gets the static field with the given name from the class.
   */
  public static <T> T getField(Class<?> type, String name) throws Exception {
    return (T) findFieldWithName(type, name).get(null);
  }

  /**
   * Gets the static field with the given type (assuming there is only one) from the class.
   */
  public static <T> T getField(Class<?> type, Class<?> fieldType) throws Exception {
    return (T) findFieldOfType(type, fieldType, false).get(null);
  }

  /**
   * Sets the field with the given name in the object with the provided value.
   */
  public static void setField(Object object, String name, Object value) throws Exception {
    findFieldWithName(object.getClass(), name).set(object, value);
  }

  /**
   * Sets the field with the given type (assuming there is only one) in the object with the provided value.
   */
  public static void setField(Object object, Class<?> fieldType, Object value) throws Exception {
    findFieldOfType(object.getClass(), fieldType, true).set(object, value);
  }

  /**
   * Sets the static field with the given name in the class with the provided value.
   */
  public static void setField(Class<?> type, String name, Object value) throws Exception {
    findFieldWithName(type, name).set(null, value);
  }

  /**
   * Sets the static field with the given type (assuming there is only one) in the class with the provided value.
   */
  public static void setField(Class<?> type, Class<?> fieldType, Object value) throws Exception {
    findFieldOfType(type, fieldType, false).set(null, value);
  }

  /**
   * Invokes the no-arg method with the given name on the object.
   */
  public static <T> T invoke(Object object, String name) throws Exception {
    return invoke(object, name, EMPTY_CLASS_ARRAY, EMPTY_OBJECT_ARRAY);
  }

  /**
   * Invokes the method with the given name and arguments on the object.
   */
  public static <T> T invoke(Object object, String name, Class<?>[] argTypes, Object[] args) throws Exception {
    return (T) findMethod(object.getClass(), name, argTypes).invoke(object, args);
  }

  /**
   * Invokes the static no-arg method with the given name on the class.
   */
  public static <T> T invoke(Class<?> type, String name) throws Exception {
    return invoke(type, name, EMPTY_CLASS_ARRAY, EMPTY_OBJECT_ARRAY);
  }

  /**
   * Invokes the static method with the given name and arguments on the class.
   */
  public static <T> T invoke(Class<?> type, String name, Class<?>[] argTypes, Object[] args) throws Exception {
    return (T) findMethod(type, name, argTypes).invoke(null, args);
  }

  private static Field findFieldWithName(Class<?> type, String name) throws Exception {
    return findFieldWithName(type, type, name);
  }

  private static Field findFieldWithName(Class<?> requestedType, Class<?> type, String name) throws Exception {
    Check.that(type != null).otherwise(() -> SimpleMessage.of("Can't find field with name {} in {}", name, requestedType));
    try {
      return makeAccessible(type.getDeclaredField(name));
    } catch (NoSuchFieldException e) {
      return findFieldWithName(requestedType, type.getSuperclass(), name);
    }
  }

  private static Field findFieldOfType(Class<?> type, Class<?> fieldType, boolean member) throws Exception {
    return findFieldOfType(type, fieldType, member ? modifiers -> !Modifier.isStatic(modifiers) : Modifier::isStatic);
  }

  private static Field findFieldOfType(Class<?> type, Class<?> fieldType, Predicate<? super Integer> apply) throws Exception {
    List<Field> match = Lists.newArrayList();
    for (Field field : listAllFields(type)) {
      if (apply.test(field.getModifiers())
          && (field.getType().isAssignableFrom(fieldType)
              || fieldType.isAssignableFrom(field.getType()))) {
        match.add(field);
      }
    }
    Check.that(!match.isEmpty()).otherwise(() -> SimpleMessage.of("Can't find field of type {} in {}", fieldType, type));
    if (match.size() == 1) {
      return makeAccessible(match.get(0));
    }
    Field exactMatch = null;
    for (Field field : match) {
      if (field.getType().equals(fieldType)) {
        if (exactMatch == null) {
          exactMatch = field;
        } else {
          exactMatch = null;
          break;
        }
      }
    }
    Check.that(exactMatch != null).otherwise(() -> SimpleMessage.of("Multiple fields of type {} in {}", fieldType, type));
    return makeAccessible(exactMatch);
  }

  private static List<Field> listAllFields(Class<?> type) throws Exception {
    if (type == null) {
      return List.of();
    }
    return ImmutableList.<Field>builder()
        .add(type.getDeclaredFields())
        .addAll(listAllFields(type.getSuperclass()))
        .build();
  }

  private static Field makeAccessible(Field field) {
    field.setAccessible(true);
    return field;
  }

  private static Method findMethod(Class<?> type, String name, Class<?>[] args) {
    return findMethod(type, type, name, args);
  }

  private static Method findMethod(Class<?> requestedType, Class<?> type, String name, Class<?>[] args) {
    Check.that(type != null).otherwise(() -> SimpleMessage.of("Can't find method with name {} in {}", name, requestedType));
    try {
      Method method = type.getDeclaredMethod(name, args);
      method.setAccessible(true);
      return method;
    } catch (NoSuchMethodException e) {
      for (Class<?> inf : type.getInterfaces()) {
        Optional<Method> method = findInterfaceMethod(inf, name, args);
        if (method.isPresent()) {
          return method.get();
        }
      }
      return findMethod(requestedType, type.getSuperclass(), name, args);
    }
  }

  private static Optional<Method> findInterfaceMethod(Class<?> type, String name, Class<?>[] args) {
    Optional<Method> method = method(type, name, args);
    if (method.isEmpty()) {
      for (Class<?> inf : type.getInterfaces()) {
        method = findInterfaceMethod(inf, name, args);
        if (method.isPresent()) {
          break;
        }
      }
    }
    return method;
  }

  private static Optional<Method> method(Class<?> type, String name, Class<?>[] args) {
    try {
      Method method = type.getDeclaredMethod(name, args);
      method.setAccessible(true);
      return Optional.of(method);
    } catch (NoSuchMethodException e) {
      return Optional.empty();
    }
  }

}
