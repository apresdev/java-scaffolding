package dev.apres.scaffolding.test;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.opentest4j.AssertionFailedError;

import dev.apres.scaffolding.log.LogAwareSingleton;

public interface TestHelper extends TestReflection {

  int SUFFIX = "Test".length();
  String INTEGRATION = "Integration";
  int INTEGRATION_SUFFIX = INTEGRATION.length();

  @AfterEach
  default void afterEachTestHelper() throws Exception {
    clearSingletonRegistry();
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

}
