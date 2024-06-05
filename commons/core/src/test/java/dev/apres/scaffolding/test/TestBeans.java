package dev.apres.scaffolding.test;

import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.time.Instant;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.util.CaseFormats;

/**
 * Ensures that the class under test satisfies all the requirements of a JavaBean.
 * <h1>Requirements for Java Beans:</h1>
 * JavaBeans are classes that encapsulate many objects into a single object (the bean). It is a Java class that should follow the following
 * conventions:
 * <ul>
 *     <li>Must implement {@link Serializable}.</li>
 *     <li>It should have a {@code public} no-arg constructor.</li>
 *     <li>All properties in java bean must be private with {@code public} getters and setter methods.</li>
 * </ul>
 * <h2>Setter and Getter Methods in Java</h2>
 * Setter and Getter Methods in Java properties are mentioned below:
 * <h3>Properties for setter methods:</h3>
 * <ul>
 *     <li>It should be {@code public} in nature.</li>
 *     <li>The return type a should be void.</li>
 *     <li>The setter method should be prefixed with the set.</li>
 *     <li>It should take some argument i.e. it should not be a no-arg method.</li>
 * </ul>
 * <h3>Properties for getter methods:</h3>
 * <ul>
 *     <li>It should be public in nature.</li>
 *     <li>The return type should not be void i.e. according to our requirement, return type we have to give the return type.</li>
 *     <li>The getter method should be prefixed with get.</li>
 *     <li>It should not take any argument.</li>
 * </ul>
 * For Boolean properties getter method name can be prefixed with either “get” or “is”. But recommended to use “is”.
 *
 * @see <a href="https://www.geeksforgeeks.org/javabean-class-java/">https://www.geeksforgeeks.org/javabean-class-java/</a>
 * @see <a href="https://en.wikipedia.org/wiki/JavaBeans">https://en.wikipedia.org/wiki/JavaBeans</a>
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public interface TestBeans extends TestHelper {

  /**
   * Allows test harnesses to provide sane instances of {@link Class}es for complex property types. That is, {@link Class}es with no default empty
   * constructor.
   *
   * @param clazz The {@link Class} of the bean property type under test.
   * @param <T> The bean property type under test.
   * @return a sane new instance value, or null if the {@link Class} is not recognized.
   */
  @SuppressWarnings("unchecked")
  default <T> T provideProperty(@Nonnull final Class<T> clazz, @Nonnull final String property) {

    final T scalar = provideScalar(clazz, property);
    if (null != scalar) {
      return scalar;
    }

    // We can extend this as needed, but we should only include classes provided by the JRE here.
    // Application specific class implementations should override the default implementation.
    if (clazz == Instant.class) {
      return (T) Instant.now();
    }

    return null;
  }

  /**
   * Allows test harnesses to provide sane instances of {@link Class}es for scalar property types. That is, {@link Class}es with no default empty
   * constructor.
   *
   * @param clazz The {@link Class} of the bean property type under test.
   * @param <T> The bean property type under test, or null if the class is not a scalar
   * @return a sane new instance value, or null if the {@link Class} is not recognized.
   */
  @SuppressWarnings("unchecked")
  default <T> T provideScalar(@Nonnull final Class<T> clazz, @Nonnull final String property) {

    // Handle the base scalar types.
    return switch (clazz.getName()) {
      case "boolean" -> (T) ((Object) true);
      case "bytes", "short", "int", "long", "float", "double" -> (T) ((Object) (float) property.length());
      case "char" -> (T) ((Object) property.charAt(0));
      default -> null;
    };

  }

  /**
   * Tests a bean property.
   *
   * <p>Finds all bean properties (has a getProperty with no arguments, and a setProperty with one argument that matches the getProperty return
   * type), and ensures the following.</p>
   *
   * <p>All bean properties start out as null with the default constructor. After setting a value with the setter, the getter returns the same
   * value.</p>
   *
   * @param member The name of the bean property to test.
   */
  @ParameterizedTest(name = "{0}")
  @MethodSource("provideBeanProperties")
  default void testBeanProperty(@Nonnull final String member) throws Exception {
    final String property = CaseFormats.toPascalCase(member);

    Class<?> tested = inferTestedClass();

    Truth.assertWithMessage("all beans must implement Serializable")
        .that(Serializable.class.isAssignableFrom(tested))
        .isTrue();

    // The bean must have a valid no-argument constructor.
    final Constructor<?> constructor = tested.getDeclaredConstructor();
    Truth.assertWithMessage("all beans must have a valid no argument constructor")
        .that(constructor)
        .isNotNull();

    Truth.assertWithMessage("all beans must have a public no argument constructor")
        .that(Modifier.isPublic(constructor.getModifiers()))
        .isNotNull();

    final Object bean = tested.getDeclaredConstructor().newInstance();
    Truth.assertThat(bean).isNotNull();

    Method getter;
    try {
      getter = tested.getDeclaredMethod("get" + property);
    } catch (NoSuchMethodException e) {
      getter = tested.getDeclaredMethod("is" + property);

      Truth.assertWithMessage("'is' accessors can only be used with booleans")
          .that(getter.getReturnType().getName())
          .isAnyOf("java.lang.Boolean", "boolean");

    }

    Truth.assertWithMessage("all bean properties must have a getter")
        .that(getter)
        .isNotNull();

    Truth.assertWithMessage("the getter must be public")
        .that(Modifier.isPublic(getter.getModifiers()))
        .isTrue();

    final Class<?> type = getter.getReturnType();
    Truth.assertWithMessage("all getters must return a value")
        .that(type)
        .isNotNull();

    final Method setter = tested.getDeclaredMethod("set" + property, type);
    Truth.assertWithMessage("all bean properties must have a setter")
        .that(setter)
        .isNotNull();

    Truth.assertWithMessage("the setter must be public")
        .that(Modifier.isPublic(setter.getModifiers()))
        .isTrue();

    Truth.assertWithMessage("the setter must return void")
        .that(setter.getReturnType().getName())
        .isEqualTo("void");

    // Force the setter to have a single parameter where the parameter name is the camelCase
    // version of the property (for consistency).
    final Parameter[] setterParams = setter.getParameters();

    // We can only check the parameter name if debug symbols are present during testing.
    if (setterParams[0].isNamePresent()) {
      Truth.assertWithMessage("the setter parameter name should be the camelCase property name")
          .that(setterParams[0].getName())
          .isEqualTo(CaseFormats.toCamelCase(property));
    }

    // Force the member to exist with the same name, in camelCase format, and ensure that the
    // member is private (for consistency).
    final Field field = tested.getDeclaredField(CaseFormats.toCamelCase(property));
    Truth.assertWithMessage("the bean property member should be the camelCase property name")
        .that(field)
        .isNotNull();

    Truth.assertWithMessage("the bean property member should be private")
        .that(Modifier.isPrivate(field.getModifiers()))
        .isTrue();

    // Try to come up with sane inputs.
    Object value;
    if (String.class == type) {
      value = "test" + property;
    } else if (type.isAssignableFrom(Number.class)) {
      value = property.length();
    } else {
      try {
        value = type.getDeclaredConstructor().newInstance();
      } catch (Exception e) {
        value = provideProperty(type, property);
      }
    }

    // Set the value then check the value.
    setter.invoke(bean, value);

    Truth.assertWithMessage("the getter should return the same value provided by the setter")
        .that(getter.invoke(bean))
        .isEqualTo(value);
  }

  /**
   * Tests all bean properties.
   *
   * @return The stream of bean properties.
   */
  default Stream<String> provideBeanProperties() throws Exception {
    Class<?> tested = inferTestedClass();

    return Reflections.listAllFields(tested)
        .stream()
        .map(Field::getName)
        .distinct();
  }

}
