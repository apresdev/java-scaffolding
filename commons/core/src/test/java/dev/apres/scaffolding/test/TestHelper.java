package dev.apres.scaffolding.test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import com.google.common.truth.Subject;
import org.junit.jupiter.api.AfterEach;
import org.opentest4j.AssertionFailedError;

import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.registry.SingletonRegistry;

public interface TestHelper extends TestReflection {

  int SUFFIX = "Test".length();
  String INTEGRATION = "Integration";
  int INTEGRATION_SUFFIX = INTEGRATION.length();

  @AfterEach
  default void afterEachTestHelper() throws Exception {
    clearSingletonRegistry();
    clearContext();
  }

  default <T> Class<? extends T> inferTestedClass() {
    String testClassName = getClass().getName();
    try {
      // assume test classes are always suffixed with Test and that the prefix is the name of the class under test
      String name = testClassName.substring(0, testClassName.length() - SUFFIX);
      if (name.endsWith(INTEGRATION)) {
        name = name.substring(0, name.length() - INTEGRATION_SUFFIX);
      }
      @SuppressWarnings("unchecked") Class<T> type = (Class<T>) Class.forName(name);
      return type;
    } catch (ClassNotFoundException e) {
      throw new AssertionFailedError("Can't infer tested class for " + testClassName, e);
    }
  }

  static void clearSingletonRegistry() throws Exception {
    Map<?, ?> map = Reflections.getField(LogAwareSingleton.class, Map.class);
    map.clear();
  }

  static void clearContext() throws Exception {
    SingletonRegistry<?> registry = Reflections.getField(Context.class, SingletonRegistry.class);
    AtomicReference<?> value = Reflections.getField(registry, AtomicReference.class);
    value.set(null);
    Context.reset();
  }

  @SafeVarargs
  static <T extends Subject> void assertAll(T subject, Consumer<T>... consumers) {
    for (final Consumer<T> consumer : consumers) {
      consumer.accept(subject);
    }
  }

}
