package io.lavyzon.commons.rest.generator;

import java.nio.file.Paths;
import java.util.List;
import javax.tools.StandardLocation;

import org.junit.jupiter.api.Test;

import io.lavyzon.commons.Defaults;
import io.lavyzon.commons.generator.annotproc.TestAnnotationProcessor;
import io.lavyzon.commons.test.BaseTest;

class DataOperationsProcessorTest extends BaseTest implements TestAnnotationProcessor {

  @Test
  void testProcessMissingOperations() throws Exception {
    compile(
        javaFile("MyOperations", """
                                 package io.lavyzon.commons.rest.generator.test;

                                 import io.lavyzon.commons.rest.generator.DataOperations;

                                 @DataOperations(
                                     operations = "operations.yaml",
                                     openApiSpec = "openapi.json"
                                 )
                                 interface MyOperations {}
                                 """),
        List.of(new DataOperationsProcessor())
    ).failsToCompile()
        .withErrorContaining("Error copying " + Paths.get("").toAbsolutePath() + "/operations.yaml "
                             + "to resource mem:///SOURCE_OUTPUT/io/lavyzon/commons/rest/generator/test/operations.yaml");
  }

  @Test
  void testProcess() throws Exception {
    compile(
        javaFile("MyOperations", """
                                 package io.lavyzon.commons.rest.generator.test;

                                 import io.lavyzon.commons.rest.generator.DataOperations;

                                 @DataOperations(
                                     operations = "src/test/resources/test-operations.yaml",
                                     openApiSpec = "openapi.json"
                                 )
                                 interface MyOperations {}
                                 """),
        List.of(new DataOperationsProcessor())
    ).compilesWithoutError()
        .and()
        .generatesSources(
            javaFile(
                "_MyOperations_DataOperations",
                """
                package io.lavyzon.commons.rest.generator.test;

                import io.lavyzon.commons.rest.generator.OpenApi;
                import javax.annotation.processing.Generated;

                @Generated({
                  "io.lavyzon.commons.rest.generator.test.MyOperations",
                  "io.lavyzon.commons.rest.generator.DataOperationsProcessor"
                })
                @OpenApi(
                    spec = "openapi.json",
                    queries = "io/lavyzon/commons/rest/generator/test/test-operations.yaml",
                    implementation = OpenApi.Implementation.JDBC,
                    operations = {
                      @OpenApi.Operation("myFirstOperation"),
                      @OpenApi.Operation("mySecondOperation"),
                      @OpenApi.Operation("myThirdOperation")
                    }
                )
                interface _MyOperations_DataOperations {}
                """
            )
        )
        .and()
        .generatesFileNamed(StandardLocation.SOURCE_OUTPUT, "io.lavyzon.commons.rest.generator.test", "test-operations.yaml")
        .withStringContents(Defaults.DEFAULT_CHARSET, """
                                                      ---
                                                      db: test
                                                      operations:
                                                        myFirstOperation: content does not matter
                                                        mySecondOperation: content does not matter
                                                        myThirdOperation: content does not matter
                                                      """);
  }

}
