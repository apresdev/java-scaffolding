package dev.apres.scaffolding.util;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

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

  private static class InnerClass {}

}
