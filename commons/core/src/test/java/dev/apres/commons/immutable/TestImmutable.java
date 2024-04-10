package dev.apres.scaffolding.immutable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.test.TestModelObject;

public interface TestImmutable<T> extends TestModelObject<T> {

  default Flags flags() {
    return new Flags(true, true, Set.of());
  }

  // checks that the static copyOf method always returns the same instance of an immutable object
  @Test
  default void testCopyOf() throws Exception {
    InstanceWrapper<T> instances = instances();
    for (Method method : instances.type().getDeclaredMethods()) {
      if ("copyOf".equals(method.getName())) {
        for (T instance : instances.allInstances()) {
          @SuppressWarnings("unchecked") T copy = (T) method.invoke(null, instance);
          Truth.assertWithMessage("copyOf method of an immutable class should return the same instance")
              .that(copy)
              .isSameInstanceAs(instance);
        }
      }
    }
  }

  // checks that the from method of the builder creates a new instance equal to the original one
  @Test
  default void testFrom() throws Exception {
    InstanceWrapper<T> instances = instances();
    Class<?> builder = builder(instances).getClass();
    Method from = builder.getMethod("from", inferTestedClass());
    Method build = builder.getMethod("build");
    for (T instance : instances.allInstances()) {
      @SuppressWarnings("unchecked") T copy = (T) build.invoke(from.invoke(builder(instances), instance));
      Truth.assertWithMessage("from method should create an equal object").that(copy).isEqualTo(instance);
      Truth.assertWithMessage("from method should create a new instance").that(copy).isNotSameInstanceAs(instance);
    }
  }

  // checks that creating an object without providing any properties throws an exception, unless the flags indicate otherwise
  // most of the time immutable objects should define at least one property, and shouldn't allow null values
  // this test can be disabled, as there may be cases where all properties have default values
  @Test
  default void testObjectValidity() throws Exception {
    if (flags().checkValid()) {
      InstanceWrapper<T> instances = instances();
      Object builder = builder(instances);
      Method build = builder.getClass().getMethod("build");
      InvocationTargetException ex = Assertions.assertThrows(InvocationTargetException.class, () -> build.invoke(builder));
      Truth.assertThat(ex)
          .hasCauseThat()
          .isInstanceOf(RuntimeException.class);
    }
  }

  // checks that all properties have a non-null, non-empty values in at least one of the instances
  // this test can be disabled with the flags, or with a list of properties allowing null or empty values
  @Test
  default void testNullValues() throws Exception {
    if (flags().checkNulls()) {
      InstanceWrapper<T> instances = instances();
      // find all methods declared by the type, properties are all exposed through a method
      Method[] methods = instances().type().getMethods();
      Set<String> missing = Sets.newHashSet();
      for (Method method : methods) {
        // for each method, check if it's a property method:
        //  - it is not static
        //  - it doesn't take any arguments
        //  - it is not void
        if (isNotStatic(method)
            && isPropertyMethod(method)
            && hasNullOrEmptyValue(instances, method)) {
          missing.add(method.getName());
        }
      }
      Truth.assertWithMessage("Test instances for the immutable object don't provide a non-null or non-empty value for all fields")
          .that(missing)
          .isEmpty();
    }
  }

  @SuppressWarnings("PMD.EmptyCatchBlock")
  private boolean hasNullOrEmptyValue(InstanceWrapper<? extends T> instances, Method method) throws Exception {
    Object value = null;
    // lookup the value for each instance, until a non-null, non-empty value is found
    for (T instance : instances.allInstances()) {
      try {
        value = method.invoke(instance);
        if (isNotNullOrEmpty(value)) {
          break;
        }
        value = Null.INSTANCE;
      } catch (Exception e) {
        // ignore
      }
    }
    String name = method.getName();
    return isNullOrEmpty(value) && !flags().nullableFields().contains(name);
  }

  private boolean isNullOrEmpty(Object value) {
    return value == null
           || Null.isNull(value)
           || value instanceof Iterable<?> iterable && Iterables.isEmpty(iterable)
           || value instanceof Map<?, ?> map && map.isEmpty()
           || value instanceof Optional<?> optional && optional.isEmpty();
  }

  private Object builder(InstanceWrapper<T> instances) throws Exception {
    Method builder = instances.type().getMethod("builder");
    return builder.invoke(null);
  }

  private boolean isNotStatic(Method method) {
    return !Modifier.isStatic(method.getModifiers());
  }

  private boolean isPropertyMethod(Method method) {
    return method.getParameterCount() == 0 && !void.class.equals(method.getReturnType());
  }

  private boolean isNotNullOrEmpty(Object value) {
    if (value == null) {
      return false;
    }
    if (value instanceof String string) {
      return !string.isEmpty();
    }
    if (value instanceof Iterable<?> iterable) {
      return !Iterables.isEmpty(iterable);
    }
    if (value instanceof Map<?, ?> map) {
      return !map.isEmpty();
    }
    if (value.getClass().isArray()) {
      return ((Object[]) value).length != 0;
    }
    return true;
  }

  record Flags(boolean checkValid, boolean checkNulls, Set<String> nullableFields) {

    public Flags alwaysValid() {
      return new Flags(false, checkNulls, nullableFields);
    }

    public Flags allowNulls() {
      return new Flags(checkValid, false, nullableFields);
    }

    public Flags nullableFields(String... fields) {
      return new Flags(checkValid, checkNulls, Set.of(fields));
    }

  }

}
