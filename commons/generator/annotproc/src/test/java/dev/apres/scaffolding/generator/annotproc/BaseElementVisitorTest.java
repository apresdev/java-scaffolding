package dev.apres.scaffolding.generator.annotproc;

import java.util.Optional;
import java.util.stream.Stream;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.element.VariableElement;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Spy;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

@TestInstance(Lifecycle.PER_CLASS)
class BaseElementVisitorTest extends BaseTest {

  private static final String CONTEXT = "context";

  @Spy
  private Element baseElement;
  @Spy
  private PackageElement pkgElement;
  @Spy
  private TypeElement typeElement;
  @Spy
  private VariableElement variableElement;
  @Spy
  private ExecutableElement executableElement;
  @Spy
  private TypeParameterElement typeParameterElement;

  private BaseElementVisitor<String, String> visitor;

  @BeforeEach
  void beforeEach() throws Exception {
    visitor = new BaseElementVisitor<>(true) {};
  }

  @Test
  void testVisitStrict() {
    Assertions.assertThrows(InvalidArgumentException.class, () -> new BaseElementVisitor<>(false) {}.visit(baseElement, CONTEXT));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("testCases")
  <E extends Element> void testVisitLenient(String name, E element, Visitor<E> lambda) {
    Truth.assertThat(lambda.visit(visitor, element, CONTEXT)).isEmpty();
  }

  private Stream<Arguments> testCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("element", baseElement, (Visitor<PackageElement>) BaseElementVisitor::visit))
        .add(Arguments.of("package", pkgElement, (Visitor<PackageElement>) BaseElementVisitor::visitPackage))
        .add(Arguments.of("type", typeElement, (Visitor<TypeElement>) BaseElementVisitor::visitType))
        .add(Arguments.of("variable", variableElement, (Visitor<VariableElement>) BaseElementVisitor::visitVariable))
        .add(Arguments.of("executable", executableElement, (Visitor<ExecutableElement>) BaseElementVisitor::visitExecutable))
        .add(Arguments.of("type parameter", typeParameterElement, (Visitor<TypeParameterElement>) BaseElementVisitor::visitTypeParameter))
        .add(Arguments.of("unknown", baseElement, (Visitor<Element>) BaseElementVisitor::visitUnknown))
        .build();
  }

  private interface Visitor<E extends Element> {

    Optional<String> visit(BaseElementVisitor<String, String> visitor, E element, String context);

  }

}
