package dev.apres.scaffolding.rest.generator;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.tools.StandardLocation;

import com.google.common.io.Resources;
import com.google.testing.compile.JavaFileObjects;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.generator.annotproc.TestAnnotationProcessor;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;

/**
 * Tests the {@link DataOperations} annotation processors, specifically the {@link DataOperationsProcessor}.
 */
class DataOperationsProcessorTest extends BaseTest implements TestAnnotationProcessor {

  /**
   * The base path where all data operations test cases are defined within the test resources' directory.
   */
  private static final String BASE_TEST_PATH = "cases/data-operations-processor";

  /**
   * The base path where all successful data operations test cases are defined within the test resources' directory.
   */
  private static final String SUCCESS_PATH = BASE_TEST_PATH + "/succeeded";

  /**
   * The base path where all failed data operations test cases are defined within the test resources' directory.
   */
  private static final String FAILED_PATH = BASE_TEST_PATH + "/failed";

  /**
   * Tests all success modes.
   *
   * @param testCase the test case
   */
  @ParameterizedTest
  @MethodSource("succeeded")
  void testSuccess(@Nonnull final String testCase) {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the input code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var input = JavaFileObjects.forResource(
        Messages.format("{}/{}/Input.java", SUCCESS_PATH, testCase)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the expected output code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expected = JavaFileObjects.forResource(
        Messages.format("{}/{}/Expected.java", SUCCESS_PATH, testCase)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the operations file.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var testOperations = Resources.asByteSource(
        Resources.getResource(
            Messages.format("{}/{}/test-operations.yaml", SUCCESS_PATH, testCase)
        )
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Compile the code and ensure the output code matches the expected code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    compile(input, List.of(new DataOperationsProcessor()))
        .compilesWithoutError()
        .and()
        .generatesSources(expected)
        .and()
        .generatesFileNamed(
            StandardLocation.SOURCE_OUTPUT,
            "dev.apres.scaffolding.rest.generator.test",
            "test-operations.yaml"
        )
        .withContents(testOperations);
  }

  /**
   * Tests all failure modes.
   *
   * @param testCase the test case
   */
  @ParameterizedTest
  @MethodSource("failed")
  void testFailed(@Nonnull final String testCase) {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the input code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var input = JavaFileObjects.forResource(
        Messages.format("{}/{}/Input.java", FAILED_PATH, testCase)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Compile the code and ensure the output fails to compile.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    compile(input, List.of(new DataOperationsProcessor()))
        .failsToCompile()
        .withErrorContaining("Error copying " + Paths.get("").toAbsolutePath() + "/operations.yaml "
                             + "to resource mem:///SOURCE_OUTPUT/dev/apres/scaffolding/rest/generator/test/operations.yaml");
  }

  /**
   * Provides a stream of arguments enumerating all success modes to be tested.
   *
   * @return the stream of arguments enumerating all success modes to be tested.
   */
  @SuppressWarnings("resource")
  static Stream<Arguments> succeeded() throws IOException {
    return Files.list(
            Path.of(Resources.getResource(SUCCESS_PATH).getFile())
        )
        .map(Path::toFile)
        .map(File::getName)
        .map(Arguments::of);
  }

  /**
   * Provides a stream of arguments enumerating all failure modes to be tested.
   *
   * @return the stream of arguments enumerating all failure modes to be tested.
   */
  @SuppressWarnings("resource")
  static Stream<Arguments> failed() throws IOException {
    return Files.list(
            Path.of(Resources.getResource(FAILED_PATH).getFile())
        )
        .map(Path::toFile)
        .map(File::getName)
        .map(Arguments::of);
  }

}
