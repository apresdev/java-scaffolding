package dev.apres.scaffolding.rest.generator;

import java.nio.file.Paths;
import java.util.List;
import javax.tools.StandardLocation;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.generator.annotproc.TestAnnotationProcessor;
import dev.apres.scaffolding.test.BaseTest;

class DataOperationsProcessorTest extends BaseTest implements TestAnnotationProcessor {

  @Test
  void testProcessMissingOperations() throws Exception {
    compile(
        javaFile("MyOperations", """
                                 package dev.apres.scaffolding.rest.generator.test;

                                 import dev.apres.scaffolding.rest.generator.DataOperations;

                                 @DataOperations(
                                     operations = "operations.yaml",
                                     openApiSpec = "openapi.json"
                                 )
                                 interface MyOperations {}
                                 """),
        List.of(new DataOperationsProcessor())
    ).failsToCompile()
        .withErrorContaining("Error copying " + Paths.get("").toAbsolutePath() + "/operations.yaml "
                             + "to resource mem:///SOURCE_OUTPUT/dev/apres/scaffolding/rest/generator/test/operations.yaml");
  }

  @Test
  void testProcess() throws Exception {
    compile(
        javaFile("MyOperations", """
                                 package dev.apres.scaffolding.rest.generator.test;

                                 import dev.apres.scaffolding.rest.generator.DataOperations;

                                 @DataOperations(
                                     operations = "src/test/resources/test-operations.yaml",
                                     openApiSpec = "openapi.json",
                                     reportEndpoint = "executeReport"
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
                package dev.apres.scaffolding.rest.generator.test;

                import dev.apres.scaffolding.rest.generator.OpenApi;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.rest.generator.test.MyOperations",
                  "dev.apres.scaffolding.rest.generator.DataOperationsProcessor"
                })
                @OpenApi(
                    spec = "openapi.json",
                    queries = "dev/apres/scaffolding/rest/generator/test/test-operations.yaml",
                    implementation = OpenApi.Implementation.JDBC,
                    operations = {
                      @OpenApi.Operation("myFirstOperation"),
                      @OpenApi.Operation("mySecondOperation"),
                      @OpenApi.Operation("myThirdOperation")
                    },
                    reportEndpoint = "executeReport",
                    reports = {
                      @OpenApi.Operation("report1"),
                      @OpenApi.Operation("report2")
                    }
                )
                interface _MyOperations_DataOperations {}
                """
            )
        )
        .and()
        .generatesFileNamed(StandardLocation.SOURCE_OUTPUT, "dev.apres.scaffolding.rest.generator.test", "test-operations.yaml")
        .withStringContents(Defaults.DEFAULT_CHARSET, """
                                                      ---
                                                      db: test
                                                      operations:
                                                        myFirstOperation: content does not matter
                                                        mySecondOperation: content does not matter
                                                        myThirdOperation: content does not matter
                                                      reports:
                                                        report1: query1
                                                        report2: query2
                                                      """);
  }

}
