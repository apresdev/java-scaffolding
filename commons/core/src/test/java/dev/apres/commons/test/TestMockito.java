package dev.apres.scaffolding.test;

import java.util.List;

import com.google.common.collect.Lists;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedConstruction;
import org.mockito.MockedConstruction.MockInitializer;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.quality.Strictness;

/**
 * Helper for the management of static and constructor mocks in mockito.
 *
 * <p>Mocks need to be closed after use, which can be done with a try-with-resource within each test, but to avoid duplicating the mock creation,
 * they can be declared in a {@link BeforeEach} method and closed in a {@link AfterEach} method. This tracks the mocks created through the utility
 * methods declared here and makes sure mocks are closed after each test.
 *
 * <p>This DOES NOT track mocks created using the {@link org.mockito.Mockito} utility directly. Those need to be closed by the test that created
 * them.
 *
 * <p>This also configures mockito to inject mocks annotated with {@link org.mockito.Mock} by invoking {@link MockitoAnnotations#openMocks(Object)}.
 * It also sets the strictness to {@link Strictness#STRICT_STUBS}.
 */
public interface TestMockito {

  List<MockedStatic<?>> STATIC_MOCKS = Lists.newArrayList();
  List<MockedConstruction<?>> CONSTRUCTOR_MOCKS = Lists.newArrayList();

  @BeforeEach
  default void beforeEachTestMockito() throws Exception {
    Mockito.mockitoSession().strictness(Strictness.STRICT_STUBS);
    MockitoAnnotations.openMocks(this);
  }

  @AfterEach
  default void afterEachTestMockito() throws Exception {
    try {
      STATIC_MOCKS.forEach(MockedStatic::close);
      CONSTRUCTOR_MOCKS.forEach(MockedConstruction::close);
    } finally {
      STATIC_MOCKS.clear();
      CONSTRUCTOR_MOCKS.clear();
    }
  }

  default <T> MockedStatic<T> staticMock(Class<T> classToMock) {
    MockedStatic<T> mock = Mockito.mockStatic(classToMock);
    STATIC_MOCKS.add(mock);
    return mock;
  }

  default <T> MockedConstruction<T> constructionMock(Class<T> classToMock) {
    MockedConstruction<T> mock = Mockito.mockConstruction(classToMock, (instance, context) -> {});
    CONSTRUCTOR_MOCKS.add(mock);
    return mock;
  }

  default <T> MockedConstruction<T> constructionMock(Class<T> classToMock, MockInitializer<T> mockInitializer) {
    MockedConstruction<T> mock = Mockito.mockConstruction(classToMock, mockInitializer);
    CONSTRUCTOR_MOCKS.add(mock);
    return mock;
  }

}
