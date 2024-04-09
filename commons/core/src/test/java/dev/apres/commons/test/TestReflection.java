package dev.apres.scaffolding.test;

@SuppressWarnings("PMD.UseVarargs")
public interface TestReflection {

  /**
   * Gets the field with the given name from the object.
   */
  default <T> T getField(Object object, String name) throws Exception {
    return Reflections.getField(object, name);
  }

  /**
   * Gets the field of the given type (assuming there is only one) from the object.
   */
  default <T> T getField(Object object, Class<T> fieldType) throws Exception {
    return Reflections.getField(object, fieldType);
  }

  /**
   * Gets the static field with the given name from the class.
   */
  default <T> T getField(Class<?> type, String name) throws Exception {
    return Reflections.getField(type, name);
  }

  /**
   * Gets the static field with the given type (assuming there is only one) from the class.
   */
  default <T> T getField(Class<?> type, Class<T> fieldType) throws Exception {
    return Reflections.getField(type, fieldType);
  }

  /**
   * Sets the field with the given name in the object with the provided value.
   */
  default void setField(Object object, String name, Object value) throws Exception {
    Reflections.setField(object, name, value);
  }

  /**
   * Sets the field with the given type (assuming there is only one) in the object with the provided value.
   */
  default void setField(Object object, Class<?> fieldType, Object value) throws Exception {
    Reflections.setField(object, fieldType, value);
  }

  /**
   * Sets the static field with the given name in the class with the provided value.
   */
  default void setField(Class<?> type, String name, Object value) throws Exception {
    Reflections.setField(type, name, value);
  }

  /**
   * Sets the static field with the given type (assuming there is only one) in the class with the provided value.
   */
  default void setField(Class<?> type, Class<?> fieldType, Object value) throws Exception {
    Reflections.setField(type, fieldType, value);
  }

  /**
   * Invokes the no-arg method with the given name on the object.
   */
  default <T> T invoke(Object object, String name) throws Exception {
    return Reflections.invoke(object, name);
  }

  /**
   * Invokes the method with the given name and arguments on the object.
   */
  default <T> T invoke(Object object, String name, Class<?>[] argTypes, Object[] args) throws Exception {
    return Reflections.invoke(object, name, argTypes, args);
  }

  /**
   * Invokes the static no-arg method with the given name on the class.
   */
  default <T> T invoke(Class<?> type, String name) throws Exception {
    return Reflections.invoke(type, name);
  }

  /**
   * Invokes the static method with the given name and arguments on the class.
   */
  default <T> T invoke(Class<?> type, String name, Class<?>[] argTypes, Object[] args) throws Exception {
    return Reflections.invoke(type, name, argTypes, args);
  }

}
