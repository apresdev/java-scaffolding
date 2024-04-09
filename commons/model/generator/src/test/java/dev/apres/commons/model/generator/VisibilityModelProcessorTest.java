package dev.apres.scaffolding.model.generator;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.message.Messages;

class VisibilityModelProcessorTest extends BaseModelProcessorTest {

  private static final String PACKAGE_PROTECTED = "/* default */";

  @ParameterizedTest(name = "{0}, {1}")
  @MethodSource("visibilityTestCases")
  void testVisibility(
      String modelAnnotation,
      String modelVisibility,
      String generatedVisibility,
      String immutableVisibility
  ) throws Exception {
    String source = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import javax.annotation.Nonnull;

        {}
        {}interface MyModel {
          @Nonnull
          String str();
        }
        """, modelAnnotation, modelVisibility);
    String expected = generatedSource(true, generatedVisibility, immutableVisibility, EMPTY, SECRET);
    compileSimple(source, expected);
  }

  private static Stream<Arguments> visibilityTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(DEFAULT_MODEL, PUBLIC, PUBLIC, SAME))
        .add(Arguments.of(DEFAULT_MODEL, PACKAGE_PROTECTED, EMPTY, SAME))
        .add(Arguments.of("@Model(visibility = Model.Visibility.PACKAGE)", PUBLIC, EMPTY, PACKAGE))
        .build();
  }

}
