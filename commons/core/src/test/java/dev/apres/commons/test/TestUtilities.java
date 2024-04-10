package dev.apres.scaffolding.test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Interface to implement for tests checking that a utility class is final and has a private constructor throwing an assertion error.
 */
public interface TestUtilities extends TestHelper {

  @Test
  default void testFinalClass() throws Exception {
    Class<?> tested = inferTestedClass();
    Truth.assertWithMessage(messagePrefix(tested) + " should be final")
        .that(Modifier.isFinal(tested.getModifiers()))
        .isTrue();
  }

  @Test
  default void testPrivateConstructor() throws Exception {
    Class<?> tested = inferTestedClass();

    Truth.assertWithMessage(messagePrefix(tested) + " should have a single constructor")
        .that(tested.getDeclaredConstructors())
        .hasLength(1);

    Constructor<?> constructor = tested.getDeclaredConstructor();
    Truth.assertWithMessage(messagePrefix(tested) + "'s constructor should be private")
        .that(Modifier.isPrivate(constructor.getModifiers()))
        .isTrue();

    constructor.setAccessible(true);
    InvocationTargetException ex = Assertions.assertThrows(InvocationTargetException.class, constructor::newInstance);
    Truth.assertWithMessage(messagePrefix(tested) + "'s constructor should throw an assertion error")
        .that(ex)
        .hasCauseThat()
        .isInstanceOf(AssertionError.class);
  }

  private String messagePrefix(Class<?> tested) {
    return "Utility class " + tested;
  }

}
