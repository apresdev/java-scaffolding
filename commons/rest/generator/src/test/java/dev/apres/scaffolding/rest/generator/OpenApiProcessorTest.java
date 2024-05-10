package dev.apres.scaffolding.rest.generator;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.tools.JavaFileObject;
import javax.tools.StandardLocation;

import com.google.common.base.CaseFormat;
import com.google.common.base.MoreObjects;
import com.google.common.io.Resources;
import com.google.testing.compile.JavaFileObjects;
import org.immutables.processor.ProxyProcessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.db.generator.SqlRecordProcessor;
import dev.apres.scaffolding.generator.annotproc.TestAnnotationProcessor;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.generator.ModelProcessor;
import dev.apres.scaffolding.rest.generator.test.OpenApiTestProcessor;
import dev.apres.scaffolding.test.BaseTest;

class OpenApiProcessorTest extends BaseTest implements TestAnnotationProcessor {

  /**
   * The base path where all data operations test cases are defined within the test resources' directory.
   */
  private static final String BASE_TEST_PATH = "cases/open-api-processor";

  /**
   * The base path where all successful data operations test cases are defined within the test resources' directory.
   */
  private static final String SUCCESS_PATH = BASE_TEST_PATH + "/succeeded";

  /**
   * The base path where all failed data operations test cases are defined within the test resources' directory.
   */
  private static final String FAILED_PATH = BASE_TEST_PATH + "/failed";

  @Test
  void testOperationsAndReports() throws Exception {
    compile(
        myApi(
            """
            @OpenApi.Operation("listMyData"),
            @OpenApi.Operation("searchMyData"),
            @OpenApi.Operation("getMyData")
            """,
            "executeReport",
            """
            @OpenApi.Operation("report1")
            """
        ),
        List.of(new OpenApiProcessor(), new ModelProcessor(), new ProxyProcessor(), new SqlRecordProcessor(), new OpenApiTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            myDataSchema("listMyData"),
            myDataSchema("searchMyData"),
            myDataSchema("getMyData"),
            javaFile(
                "_MyApi_Endpoint",
                """
                package dev.apres.scaffolding.rest.generator.test;

                import dev.apres.scaffolding.io.InputStreamSupplier;
                import dev.apres.scaffolding.io.IoSuppliers;
                import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint;
                import dev.apres.scaffolding.util.Resources;
                import io.javalin.http.Context;
                import java.lang.Override;
                import javax.annotation.processing.Generated;
                import javax.inject.Inject;
                import javax.inject.Singleton;

                @Generated({
                  "dev.apres.scaffolding.rest.generator.test.MyApi",
                  "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                })
                @Singleton
                class _MyApi_Endpoint extends QueryEndpoint {
                  @Inject
                  _MyApi_Endpoint() {
                    super();
                  }

                  @Override
                  protected InputStreamSupplier queries() {
                    return IoSuppliers.from(Resources.find("test-operations.yaml").get());
                  }

                  void listMyData(Context context) {
                    execute(context, "listMyData", QueryEndpoint.Type.LIST, _MyApi_ListMyDataResponse_Schema_SqlRecordBuilder::buildByName);
                  }

                  void searchMyData(Context context) {
                    execute(context, "searchMyData", QueryEndpoint.Type.LIST, _MyApi_SearchMyDataResponse_Schema_SqlRecordBuilder::buildByName);
                  }

                  void getMyData(Context context) {
                    execute(context, "getMyData", QueryEndpoint.Type.GET, _MyApi_GetMyDataResponse_Schema_SqlRecordBuilder::buildByName);
                  }
                }
                """
            ),
            javaFile(
                "_MyApi_Module",
                """
                package dev.apres.scaffolding.rest.generator.test;

                import dagger.Module;
                import dagger.Provides;
                import dagger.multibindings.IntoSet;
                import io.javalin.http.HandlerType;
                import io.javalin.router.Endpoint;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.rest.generator.test.MyApi",
                  "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                })
                @Module
                interface _MyApi_Module {
                  @Provides
                  @IntoSet
                  static Endpoint provideListMyDataEndpoint(_MyApi_Endpoint endpoint) {
                    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/my-data").handler(endpoint::listMyData);
                  }
                  @Provides
                  @IntoSet
                  static Endpoint provideSearchMyDataEndpoint(_MyApi_Endpoint endpoint) {
                    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/my-data").handler(endpoint::searchMyData);
                  }
                  @Provides
                  @IntoSet
                  static Endpoint provideGetMyDataEndpoint(_MyApi_Endpoint endpoint) {
                    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/my-data/{myId}").handler(endpoint::getMyData);
                  }
                  @Provides
                  @IntoSet
                  static Endpoint provideReportEndpoint(_MyApi_Endpoint endpoint) {
                    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/reports/{reportId}")
                      .handler(ctx -> endpoint.report(ctx, "reportId"));
                  }
                }
                """
            )
        )
        .and()
        .generatesFileNamed(StandardLocation.SOURCE_OUTPUT, "dev.apres.scaffolding.rest.generator.test", "_MyApi_reports_metadata.yaml")
        .withStringContents(Defaults.DEFAULT_CHARSET, """
                                                      ---
                                                      report1:
                                                      - name: "col1"
                                                        columnType: "dimension"
                                                        dataType:
                                                          type: "string"
                                                        sortable: true
                                                      - name: "col2"
                                                        columnType: "measure"
                                                        dataType:
                                                          type: "number"
                                                        sortable: false
                                                      """);
  }

  @Test
  void testTypes() throws Exception {
    compile(
        myApi("""
              @OpenApi.Operation("listMyTypes")
              """),
        List.of(new OpenApiProcessor(), new ModelProcessor(), new ProxyProcessor(), new SqlRecordProcessor(), new OpenApiTestProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            javaFile(
                "_MyApi_ListMyTypesResponse_Schema",
                """
                package dev.apres.scaffolding.rest.generator.test;

                import dev.apres.scaffolding.db.sql.SqlRecord;
                import dev.apres.scaffolding.model.annotation.Model;
                import dev.apres.scaffolding.property.PropertyBasedObject;
                import java.lang.Boolean;
                import java.lang.Double;
                import java.lang.Long;
                import java.lang.String;
                import java.math.BigDecimal;
                import java.math.BigInteger;
                import java.net.URI;
                import java.time.LocalDate;
                import java.time.LocalTime;
                import java.time.ZonedDateTime;
                import java.util.List;
                import java.util.UUID;
                import javax.annotation.Nonnull;
                import javax.annotation.Nullable;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.rest.generator.test.MyApi",
                  "listMyTypes",
                  "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                })
                @Model(modelNamePattern = "_MyApi_ListMyTypesResponse_Model")
                @SqlRecord
                interface _MyApi_ListMyTypesResponse_Schema extends PropertyBasedObject<_MyApi_ListMyTypesResponse_Schema> {
                  @Model.Property(name = "string")
                  @Nullable
                  String string();

                  @Model.Property(name = "date_time")
                  @Nullable
                  ZonedDateTime dateTime();

                  @Model.Property(name = "date")
                  @Nullable
                  LocalDate date();

                  @Model.Property(name = "time")
                  @Nullable
                  LocalTime time();

                  @Model.Property(name = "uuid")
                  @Nonnull
                  UUID uuid();

                  @Model.Property(name = "uri")
                  @Nullable
                  URI uri();

                  @Model.Property(name = "number")
                  @Nullable
                  BigDecimal number();

                  @Model.Property(name = "integer")
                  @Nullable
                  BigInteger integer();

                  @Model.Property(name = "decimal")
                  @Nullable
                  Double decimal();

                  @Model.Property(name = "int_num")
                  @Nullable
                  Long intNum();

                  @Model.Property(name = "bool")
                  @Nullable
                  Boolean bool();

                  @Model.Property(name = "list")
                  @Nonnull
                  List<String> list();
                }
                """
            ),
            myEndpoint("listMyTypes"),
            myModule("listMyTypes", "my-types")
        );
  }

  @Test
  void testNested() throws Exception {
    compile(
        myApi("""
              @OpenApi.Operation("listMyNested")
              """),
        List.of(new OpenApiProcessor(), new ModelProcessor(), new ProxyProcessor(), new SqlRecordProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            javaFile(
                "_MyApi_ListMyNestedResponse_Schema",
                """
                package dev.apres.scaffolding.rest.generator.test;

                import dev.apres.scaffolding.db.sql.SqlRecord;
                import dev.apres.scaffolding.model.annotation.Model;
                import dev.apres.scaffolding.property.PropertyBasedObject;
                import java.util.List;
                import javax.annotation.Nonnull;
                import javax.annotation.Nullable;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.rest.generator.test.MyApi",
                  "listMyNested",
                  "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                })
                @Model(modelNamePattern = "_MyApi_ListMyNestedResponse_Model")
                @SqlRecord
                interface _MyApi_ListMyNestedResponse_Schema extends PropertyBasedObject<_MyApi_ListMyNestedResponse_Schema> {
                  @Model.Property(name = "nested")
                  @Nullable
                  _MyApi_ListMyNested_Nested_Schema nested();

                  @Model.Property(name = "list")
                  @Nonnull
                  List<_MyApi_ListMyNested_List_Schema> list();
                }
                """
            ),
            myDataSchema("ListMyNested_Nested", "listMyNested"),
            myDataSchema("ListMyNested_List", "listMyNested"),
            myEndpoint("listMyNested"),
            myModule("listMyNested", "my-nested")
        );
  }

  @Test
  void testDuplicateInner() throws Exception {
    compile(
        myApi("""
              @OpenApi.Operation("getDuplicateInner")
              """),
        List.of(new OpenApiProcessor(), new ModelProcessor(), new ProxyProcessor(), new SqlRecordProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            javaFile(
                "_MyApi_GetDuplicateInnerResponse_Schema",
                """
                package dev.apres.scaffolding.rest.generator.test;

                import dev.apres.scaffolding.db.sql.SqlRecord;
                import dev.apres.scaffolding.model.annotation.Model;
                import dev.apres.scaffolding.property.PropertyBasedObject;
                import javax.annotation.Nullable;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.rest.generator.test.MyApi",
                  "getDuplicateInner",
                  "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                })
                @Model(modelNamePattern = "_MyApi_GetDuplicateInnerResponse_Model")
                @SqlRecord
                interface _MyApi_GetDuplicateInnerResponse_Schema extends PropertyBasedObject<_MyApi_GetDuplicateInnerResponse_Schema> {
                  @Model.Property(name = "inner1")
                  @Nullable
                  _MyApi_GetDuplicateInner_Inner1_Schema inner1();

                  @Model.Property(name = "inner2")
                  @Nullable
                  _MyApi_GetDuplicateInner_Inner2_Schema inner2();
                }
                """
            ),
            myInnerSchema(1),
            myInnerNestedSchema(1),
            myInnerSchema(2),
            myInnerNestedSchema(2),
            myEndpoint("getDuplicateInner", "GET"),
            myModule("getDuplicateInner", "my-data/inner/{myId}")
        );
  }

  @Test
  void testParameters() throws Exception {
    compile(
        myApi("""
              @OpenApi.Operation("listMyDataWithParams")
              """),
        List.of(new OpenApiProcessor(), new ModelProcessor(), new ProxyProcessor(), new SqlRecordProcessor())
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            myDataSchema("listMyDataWithParams"),
            javaFile(
                "_MyApi_Endpoint",
                """
                package dev.apres.scaffolding.rest.generator.test;

                import dev.apres.scaffolding.io.InputStreamSupplier;
                import dev.apres.scaffolding.io.IoSuppliers;
                import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint;
                import dev.apres.scaffolding.util.Resources;
                import io.javalin.http.Context;
                import java.lang.Override;
                import javax.annotation.processing.Generated;
                import javax.inject.Inject;
                import javax.inject.Singleton;

                @Generated({
                  "dev.apres.scaffolding.rest.generator.test.MyApi",
                  "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                })
                @Singleton
                class _MyApi_Endpoint extends QueryEndpoint {
                  @Inject
                  _MyApi_Endpoint() {
                    super();
                  }

                  @Override
                  protected InputStreamSupplier queries() {
                    return IoSuppliers.from(Resources.find("test-operations.yaml").get());
                  }

                  void listMyDataWithParams(Context context) {
                    execute(context, "listMyDataWithParams", QueryEndpoint.Type.LIST,
                      _MyApi_ListMyDataWithParamsResponse_Schema_SqlRecordBuilder::buildByName);
                  }
                }
                """
            ),
            myModule("listMyDataWithParams", "my-params")
        );
  }

  /**
   * Tests all success modes.
   *
   * @param testCase the test case
   */
  @ParameterizedTest
  @MethodSource("succeeded")
  void testSuccess(@Nonnull final String testCase) throws IOException, URISyntaxException {

    final var inputPath = Messages.format("{}/{}/input", SUCCESS_PATH, testCase);
    final var expectedPath = Messages.format("{}/{}/expected", SUCCESS_PATH, testCase);
    final var expectedSourcesPath = Messages.format("{}/sources", expectedPath, testCase);
    final var expectedFilesPath = Messages.format("{}/files", expectedPath, testCase);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the input code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final List<JavaFileObject> inputSources;
    try (var files = Files.list(Path.of(Resources.getResource(inputPath).getFile()))) {
      inputSources = files
          .map(Path::toFile)
          .map(File::getName)
          .map(fileName -> JavaFileObjects.forResource(
                   Messages.format("{}/{}", inputPath, fileName)
               )
          )
          .toList();
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the expectedSources output code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final List<JavaFileObject> expectedSources;
    try (var files = Files.list(Path.of(Resources.getResource(expectedSourcesPath).getFile()))) {
      expectedSources = files
          .map(Path::toFile)
          .map(File::getName)
          .map(fileName -> JavaFileObjects.forResource(
                   Messages.format("{}/{}", expectedSourcesPath, fileName)
               )
          )
          .toList();
    }

    final List<String> expectedFiles;

    final var loader = MoreObjects.firstNonNull(Thread.currentThread().getContextClassLoader(), Thread.currentThread().getContextClassLoader());
    final var filesUrl = loader.getResource(expectedFilesPath);

    if (null != filesUrl) {
      try (var files = Files.list(Path.of(filesUrl.toURI()))) {
        expectedFiles = files
            .map(Path::toFile)
            .map(File::getName)
            .toList();
      }
    } else {
      expectedFiles = List.of();
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Compile the code and ensure the output code matches the expectedSources code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var tester = compile(
        inputSources,
        List.of(new OpenApiProcessor(), new ModelProcessor(), new ProxyProcessor(), new SqlRecordProcessor(), new OpenApiTestProcessor())
    )
        .compilesWithoutError();

    expectedSources.forEach(
        file -> tester.and().generatesSources(file)
    );

    expectedFiles.forEach(
        fileName -> tester.and().generatesFileNamed(
                StandardLocation.SOURCE_OUTPUT,
                "dev.apres.scaffolding.rest.generator.test",
                fileName
            )
            .withStringContents(
                Defaults.DEFAULT_CHARSET,
                resourceAsString(
                    Messages.format("{}/{}", expectedFilesPath, fileName)
                )
            )
    );
  }

  /**
   * Tests all failure modes.
   *
   * @param testCase the test case
   */
  @ParameterizedTest
  @MethodSource("failed")
  void testFailed(@Nonnull final String testCase) throws IOException {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the input code.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var input = JavaFileObjects.forResource(
        Messages.format("{}/{}/Input.java", FAILED_PATH, testCase)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the operations file.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedError = resourceAsString(
        Messages.format("{}/{}/expected-error.txt", FAILED_PATH, testCase)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Compile the code and ensure the output fails to compile.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    compile(input, List.of(new OpenApiProcessor(), new OpenApiTestProcessor()))
        .failsToCompile()
        .withErrorContaining(expectedError.trim());
  }

  private JavaFileObject myApi(final String operations) {
    return myApi(operations, "", "");
  }

  private JavaFileObject myApi(final String operations, final String reportEndpoint, final String reports) {
    return javaFile("MyApi", Messages.format(
        """
        package dev.apres.scaffolding.rest.generator.test;

        import dev.apres.scaffolding.rest.generator.OpenApi;

        @OpenApi(
            spec = "src/test/resources/test-spec.json",
            queries = "test-operations.yaml",
            operations = {
                {}
            },
            reportEndpoint = "{}",
            reports = {
                {}
            }
        )
        interface MyApi {}
        """, operations, reportEndpoint, reports
    ));
  }

  private JavaFileObject myDataSchema(final String operation) {
    return myDataSchema(CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, operation) + "Response", operation);
  }

  private JavaFileObject myDataSchema(final String name, final String operation) {
    return javaFile(
        Messages.format("_MyApi_{}_Schema", name),
        Messages.format("""
                        package dev.apres.scaffolding.rest.generator.test;

                        import dev.apres.scaffolding.db.sql.SqlRecord;
                        import dev.apres.scaffolding.model.annotation.Model;
                        import dev.apres.scaffolding.property.PropertyBasedObject;
                        import java.lang.String;
                        import java.math.BigDecimal;
                        import javax.annotation.Nullable;
                        import javax.annotation.processing.Generated;

                        @Generated({
                          "dev.apres.scaffolding.rest.generator.test.MyApi",
                          "{}",
                          "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                        })
                        @Model(modelNamePattern = "_MyApi_{}_Model")
                        @SqlRecord
                        interface _MyApi_{}_Schema extends PropertyBasedObject<_MyApi_{}_Schema> {
                          @Model.Property(name = "str")
                          @Nullable
                          String str();

                          @Model.Property(name = "num")
                          @Nullable
                          BigDecimal num();
                        }
                        """, operation, name, name, name)
    );
  }

  private JavaFileObject myInnerSchema(final int index) {
    return javaFile(
        Messages.format("_MyApi_GetDuplicateInner_Inner{}_Schema", index),
        Messages.format("""
                        package dev.apres.scaffolding.rest.generator.test;

                        import dev.apres.scaffolding.db.sql.SqlRecord;
                        import dev.apres.scaffolding.model.annotation.Model;
                        import dev.apres.scaffolding.property.PropertyBasedObject;
                        import javax.annotation.Nullable;
                        import javax.annotation.processing.Generated;

                        @Generated({
                          "dev.apres.scaffolding.rest.generator.test.MyApi",
                          "getDuplicateInner",
                          "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                        })
                        @Model(modelNamePattern = "_MyApi_GetDuplicateInner_Inner{}_Model")
                        @SqlRecord
                        interface _MyApi_GetDuplicateInner_Inner{}_Schema extends PropertyBasedObject<_MyApi_GetDuplicateInner_Inner{}_Schema> {
                          @Model.Property(name = "nested")
                          @Nullable
                          _MyApi_GetDuplicateInner_Inner{}_Nested_Schema nested();
                        }
                        """, index, index, index, index)
    );
  }

  private JavaFileObject myInnerNestedSchema(final int index) {
    return javaFile(
        Messages.format("_MyApi_GetDuplicateInner_Inner{}_Nested_Schema", index),
        Messages.format("""
                        package dev.apres.scaffolding.rest.generator.test;

                        import dev.apres.scaffolding.db.sql.SqlRecord;
                        import dev.apres.scaffolding.model.annotation.Model;
                        import dev.apres.scaffolding.property.PropertyBasedObject;
                        import java.lang.String;
                        import javax.annotation.Nullable;
                        import javax.annotation.processing.Generated;

                        @Generated({
                          "dev.apres.scaffolding.rest.generator.test.MyApi",
                          "getDuplicateInner",
                          "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                        })
                        @Model(modelNamePattern = "_MyApi_GetDuplicateInner_Inner{}_Nested_Model")
                        @SqlRecord
                        interface _MyApi_GetDuplicateInner_Inner{}_Nested_Schema
                          extends PropertyBasedObject<_MyApi_GetDuplicateInner_Inner{}_Nested_Schema> {

                          @Model.Property(name = "name")
                          @Nullable
                          String name();
                        }
                        """, index, index, index, index)
    );
  }

  private JavaFileObject myEndpoint(final String operation) {
    return myEndpoint(operation, "LIST");
  }

  private JavaFileObject myEndpoint(final String operation, final String type) {
    return javaFile(
        "_MyApi_Endpoint",
        Messages.format("""
                        package dev.apres.scaffolding.rest.generator.test;

                        import dev.apres.scaffolding.io.InputStreamSupplier;
                        import dev.apres.scaffolding.io.IoSuppliers;
                        import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint;
                        import dev.apres.scaffolding.util.Resources;
                        import io.javalin.http.Context;
                        import java.lang.Override;
                        import javax.annotation.processing.Generated;
                        import javax.inject.Inject;
                        import javax.inject.Singleton;

                        @Generated({
                          "dev.apres.scaffolding.rest.generator.test.MyApi",
                          "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                        })
                        @Singleton
                        class _MyApi_Endpoint extends QueryEndpoint {
                          @Inject
                          _MyApi_Endpoint() {
                            super();
                          }

                          @Override
                          protected InputStreamSupplier queries() {
                            return IoSuppliers.from(Resources.find("test-operations.yaml").get());
                          }

                          void {}(Context context) {
                            execute(context, "{}", QueryEndpoint.Type.{}, _MyApi_{}Response_Schema_SqlRecordBuilder::buildByName);
                          }
                        }
                        """, operation, operation, type, CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, operation))
    );
  }

  private JavaFileObject myModule(final String operation, final String path) {
    return javaFile(
        "_MyApi_Module",
        Messages.format("""
                        package dev.apres.scaffolding.rest.generator.test;

                        import dagger.Module;
                        import dagger.Provides;
                        import dagger.multibindings.IntoSet;
                        import io.javalin.http.HandlerType;
                        import io.javalin.router.Endpoint;
                        import javax.annotation.processing.Generated;

                        @Generated({
                          "dev.apres.scaffolding.rest.generator.test.MyApi",
                          "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
                        })
                        @Module
                        interface _MyApi_Module {
                          @Provides
                          @IntoSet
                          static Endpoint provide{}Endpoint(_MyApi_Endpoint endpoint) {
                            return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/{}").handler(endpoint::{});
                          }
                        }
                        """, CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, operation), path, operation)
    );
  }

  static String resourceAsString(@Nonnull final String path) {
    try {
      return new String(
          Resources.toByteArray(
              Resources.getResource(
                  path
              )
          ),
          Defaults.DEFAULT_CHARSET
      )
          .replace("\r\n", "\n");
    } catch (final IOException e) {
      throw new RuntimeException(e);
    }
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
