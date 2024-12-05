package dev.apres.scaffolding.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

@SuppressWarnings("PMD.InstantiationToGetClass")
class ClassesTest extends BaseTest implements TestUtilities {

  @Test
  void testLoadIfPresent() throws Exception {
    Truth.assertThat(Classes.loadIfPresent("java.lang.Object")).hasValue(Object.class);
  }

  @Test
  void testLoadIfPresentMissing() throws Exception {
    Truth.assertThat(Classes.loadIfPresent("missing.Class")).isEmpty();
  }

  @Test
  void testSimpleName() throws Exception {
    Truth.assertThat(Classes.simpleName(Object.class)).isEqualTo("Object");
  }

  @Test
  void testSimpleNameInnerClass() throws Exception {
    Truth.assertThat(Classes.simpleName(InnerClass.class)).isEqualTo("InnerClass");
  }

  @Test
  void testSimpleNameAnonymousClass() throws Exception {
    Truth.assertThat(Classes.simpleName(new InnerClass() {}.getClass())).isEmpty();
  }

  @Test
  void testSimpleNameLambda() throws Exception {
    Truth.assertThat(Classes.simpleName(((Runnable) () -> {}).getClass())).startsWith("ClassesTest$$Lambda$");
  }

  @SuppressWarnings("rawtypes")
  @Test
  void testCast() {

    final Object input = new ArrayList();
    final var output = Classes.cast(List.class, input);

    Truth.assertThat(output).isNotNull();
  }

  @Test
  void testCastNull() {
    Truth.assertThat(Classes.cast(List.class, null)).isNull();
  }

  @Test
  void testCastInvalid() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> {
          final Object input = "test";
          Classes.cast(List.class, input);
        }
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("cannot cast String to List");
  }

  private static class InnerClass {}

}
