package dev.apres.scaffolding.rest.generator.test.models;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import io.swagger.v3.oas.models.media.Schema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.Reflections;

class ModelGeneratorGeneratorTest extends BaseTest {

  @Mock
  ProcessorContext context;
  @Mock
  Resolver resolver;
  ClassName className;

  @BeforeEach
  void setUp() {
    className = ClassName.get(ModelGeneratorGeneratorTest.class);
    doAnswer(invocationOnMock -> invocationOnMock.getArguments()[0])
        .when(resolver).resolve(any(Schema.class));
  }

  @Test
  void testUnsupportedType() {
    final var harness = new ModelGeneratorGenerator(resolver);
    final var cause = assertThrows(
        UnsupportedOperationException.class,
        () -> harness.generateValue(
            context,
            "myProp",
            ClassName.get(ModelGeneratorGeneratorTest.class),
            new Schema<>().type("invalid")
        )
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("unsupported data type [invalid]");
  }

  @Test
  void testUnsupportedFormat() {
    final var harness = new ModelGeneratorGenerator(resolver);
    final var cause = assertThrows(
        UnsupportedOperationException.class,
        () -> harness.generateValue(
            context,
            "myProp",
            ClassName.get(ModelGeneratorGeneratorTest.class),
            new Schema<>().type("string").format("invalid")
        )
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("unsupported format detected [invalid]");
  }

  @ParameterizedTest(name = "{0} - {1}")
  @MethodSource("values")
  <T> void testGenerateValue(
      @Nonnull final String type,
      @Nonnull final String name,
      @Nonnull final Schema<T> schema,
      @Nonnull final CodeBlock expected
  ) {
    final var harness = new ModelGeneratorGenerator(resolver);
    final var output = harness.generateValue(context, "foo", className, schema);
    Truth.assertThat(output).isEqualTo(expected);
  }

  @ParameterizedTest(name = "{0} - {1}")
  @MethodSource("models")
  <T> void testGenerateModels(
      @Nonnull final String name,
      @Nonnull final Schema<T> schema,
      @Nonnull final CodeBlock expected
  ) throws Exception {
    final var harness = new ModelGeneratorGenerator(resolver);
    final MethodSpec output = Reflections.invoke(
        harness,
        "generateModelWithSuppliedGenerator",
        new Class[] { ClassName.class, Schema.class },
        new Object[] { ClassName.get("com.example", name), schema }
    );

    Truth.assertThat(output.code).isEqualTo(expected);
  }

  static Stream<Arguments> values() {
    return Stream.of(
            strings(),
            integers(),
            numbers(),
            enums(),
            examples(),
            booleans(),
            nulls()
        )
        .flatMap(Function.identity());
  }

  static Stream<Arguments> models() {
    return Stream.of(
            requiresOneOf()
        )
        .flatMap(Function.identity());
  }

  static Stream<Arguments> strings() {
    return Stream.of(
        Arguments.of(
            "string",
            "unbounded",
            new Schema<>().type("string"),
            CodeBlock.of("generator.string(null, null)")
        ),
        Arguments.of(
            "string",
            "w/ min length",
            new Schema<>().type("string").minLength(5),
            CodeBlock.of("generator.string(null, 5)")
        ),
        Arguments.of(
            "string",
            "w/ max length",
            new Schema<>().type("string").maxLength(10),
            CodeBlock.of("generator.string(10, null)")
        ),
        Arguments.of(
            "string",
            "w/ min and max length",
            new Schema<>().type("string").minLength(5).maxLength(10),
            CodeBlock.of("generator.string(10, 5)")
        ),
        Arguments.of(
            "string",
            "w/ pattern",
            new Schema<>().type("string").pattern("[a-zA-Z0-9]{10}"),
            CodeBlock.of("generator.pattern($S)", "[a-zA-Z0-9]{10}")
        ),

        // Formats
        Arguments.of(
            "string",
            "w/ format=date-time",
            new Schema<>().type("string").format("date-time"),
            CodeBlock.of("generator.dateTime()")
        ),
        Arguments.of(
            "string",
            "w/ format=date",
            new Schema<>().type("string").format("date"),
            CodeBlock.of("generator.date()")
        ),
        Arguments.of(
            "string",
            "w/ format=time",
            new Schema<>().type("string").format("time"),
            CodeBlock.of("generator.time()")
        ),
        Arguments.of(
            "string",
            "w/ format=email",
            new Schema<>().type("string").format("email"),
            CodeBlock.of("generator.email()")
        ),
        Arguments.of(
            "string",
            "w/ format=uuid",
            new Schema<>().type("string").format("uuid"),
            CodeBlock.of("generator.uuid()")
        ),
        Arguments.of(
            "string",
            "w/ format=uri",
            new Schema<>().type("string").format("uri"),
            CodeBlock.of("generator.uri()")
        ),
        Arguments.of(
            "string",
            "w/ format=hostname",
            new Schema<>().type("string").format("hostname"),
            CodeBlock.of("generator.hostname()")
        ),
        Arguments.of(
            "string",
            "w/ format=ipv4",
            new Schema<>().type("string").format("ipv4"),
            CodeBlock.of("generator.ipv4()")
        ),
        Arguments.of(
            "string",
            "w/ format=ipv6",
            new Schema<>().type("string").format("ipv6"),
            CodeBlock.of("generator.ipv6()")
        ),
        Arguments.of(
            "string",
            "w/ format=ip-address",
            new Schema<>().type("string").format("ip-address"),
            CodeBlock.of("generator.ipAddress()")
        )
    );
  }

  static Stream<Arguments> integers() {
    return Stream.of(
        Arguments.of(
            "integer",
            "unbounded",
            new Schema<>().type("integer"),
            CodeBlock.of("generator.integer(null, null, null)")
        ),
        Arguments.of(
            "integer",
            "w/ minimum",
            new Schema<>().type("integer").minimum(BigDecimal.valueOf(5L)),
            CodeBlock.of("generator.integer(null, 5L, null)")
        ),
        Arguments.of(
            "integer",
            "w/ maximum",
            new Schema<>().type("integer").maximum(BigDecimal.valueOf(10L)),
            CodeBlock.of("generator.integer(10L, null, null)")
        ),
        Arguments.of(
            "integer",
            "w/ minimum and maximum",
            new Schema<>().type("integer").minimum(BigDecimal.valueOf(5L)).maximum(BigDecimal.valueOf(10L)),
            CodeBlock.of("generator.integer(10L, 5L, null)")
        ),
        Arguments.of(
            "integer",
            "w/ multipleOf",
            new Schema<>().type("integer").multipleOf(BigDecimal.valueOf(3L)),
            CodeBlock.of("generator.integer(null, null, 3L)")
        ),
        Arguments.of(
            "integer",
            "w/ minimum and multipleOf",
            new Schema<>().type("integer").minimum(BigDecimal.valueOf(5L)).multipleOf(BigDecimal.valueOf(3)),
            CodeBlock.of("generator.integer(null, 5L, 3L)")
        ),
        Arguments.of(
            "integer",
            "w/ maximum and multipleOf",
            new Schema<>().type("integer").maximum(BigDecimal.valueOf(10L)).multipleOf(BigDecimal.valueOf(3L)),
            CodeBlock.of("generator.integer(10L, null, 3L)")
        ),
        Arguments.of(
            "integer",
            "w/ minimum, maximum, and multipleOf",
            new Schema<>().type("integer").minimum(BigDecimal.valueOf(5L)).maximum(BigDecimal.valueOf(10L)).multipleOf(BigDecimal.valueOf(3L)),
            CodeBlock.of("generator.integer(10L, 5L, 3L)")
        )
    );
  }

  static Stream<Arguments> numbers() {
    return Stream.of(
        Arguments.of(
            "number",
            "unbounded",
            new Schema<>().type("number"),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(null, null, null))")
        ),
        Arguments.of(
            "number",
            "w/ minimum",
            new Schema<>().type("number").minimum(BigDecimal.valueOf(1.1)),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(null, 1.1, null))")
        ),
        Arguments.of(
            "number",
            "w/ maximum",
            new Schema<>().type("number").maximum(BigDecimal.valueOf(5.5)),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(5.5, null, null))")
        ),
        Arguments.of(
            "number",
            "w/ minimum and maximum",
            new Schema<>().type("number").minimum(BigDecimal.valueOf(1.1)).maximum(BigDecimal.valueOf(5.5)),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(5.5, 1.1, null))")
        ),
        Arguments.of(
            "number",
            "w/ multipleOf",
            new Schema<>().type("number").multipleOf(BigDecimal.valueOf(0.1)),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(null, null, 0.1))")
        ),
        Arguments.of(
            "number",
            "w/ minimum and multipleOf",
            new Schema<>().type("number").minimum(BigDecimal.valueOf(1.1)).multipleOf(BigDecimal.valueOf(0.1)),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(null, 1.1, 0.1))")
        ),
        Arguments.of(
            "number",
            "w/ maximum and multipleOf",
            new Schema<>().type("number").maximum(BigDecimal.valueOf(5.5)).multipleOf(BigDecimal.valueOf(0.1)),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(5.5, null, 0.1))")
        ),
        Arguments.of(
            "number",
            "w/ minimum, maximum, and multipleOf",
            new Schema<>().type("number").minimum(BigDecimal.valueOf(1.1)).maximum(BigDecimal.valueOf(5.5)).multipleOf(BigDecimal.valueOf(0.1)),
            CodeBlock.of("java.math.BigDecimal.valueOf(generator.decimal(5.5, 1.1, 0.1))")
        )
    );
  }

  static Stream<Arguments> booleans() {
    return Stream.of(
        Arguments.of(
            "boolean",
            "unbounded",
            new Schema<>().type("boolean"),
            CodeBlock.of("generator.bool()")
        )
    );
  }

  static Stream<Arguments> nulls() {
    return Stream.of(
        Arguments.of(
            "null",
            "unbounded",
            new Schema<>().type("null"),
            CodeBlock.of("null")
        )
    );
  }

  static Stream<Arguments> enums() {
    return Stream.of(
        Arguments.of(
            "string",
            "enum",
            new Schema<>().type("string")._enum(List.of("a", "b", "c")),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of("a", "b", "c"))\
                """
            )
        ),
        Arguments.of(
            "integer",
            "enum",
            new Schema<>().type("integer")._enum(List.of(1, 2, 3)),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of(1L, 2L, 3L))\
                """
            )
        ),
        Arguments.of(
            "number",
            "enum",
            new Schema<>().type("number")._enum(List.of(1.1, 2.2, 3.3)),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of(java.math.BigDecimal.valueOf(1.1), \
                java.math.BigDecimal.valueOf(2.2), java.math.BigDecimal.valueOf(3.3)))\
                """
            )
        ),
        Arguments.of(
            "boolean",
            "enum",
            new Schema<>().type("boolean")._enum(List.of(true)),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of(true))\
                """
            )
        )
    );
  }

  static Stream<Arguments> examples() {
    return Stream.of(
        Arguments.of(
            "string",
            "x-apres-examples",
            new Schema<>().type("string").extensions(Map.of("x-apres-examples", List.of("a", "b", "c"))),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of("a", "b", "c"))\
                """
            )
        ),
        Arguments.of(
            "integer",
            "x-apres-examples",
            new Schema<>().type("integer").extensions(Map.of("x-apres-examples", List.of(1, 2, 3))),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of(1, 2, 3))\
                """
            )
        ),
        Arguments.of(
            "number",
            "x-apres-examples",
            new Schema<>().type("number").extensions(Map.of("x-apres-examples", List.of(1.1, 2.2, 3.3))),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of(1.1, 2.2, 3.3))\
                """
            )
        ),
        Arguments.of(
            "boolean",
            "x-apres-examples",
            new Schema<>().type("boolean").extensions(Map.of("x-apres-examples", List.of(true))),
            CodeBlock.of(
                """
                generator.getRandom(java.util.List.of(true))\
                """
            )
        )
    );
  }

  @SuppressWarnings("unchecked")
  static Stream<Arguments> requiresOneOf() {
    return Stream.of(
        Arguments.of(
            "Vehicle",
            new Schema<>()
                .type("object")
                .required(List.of("engine"))
                .properties(
                    Map.of(
                        "engine", new Schema<String>().type("string"),
                        "propeller", new Schema<String>().type("string"),
                        "tread", new Schema<String>().type("string"),
                        "wheel", new Schema<String>().type("string")
                    )
                )
                .extensions(
                    Map.of(
                        "x-apres-requires-one-of",
                        List.of(
                            List.of("tread"),
                            List.of("wheel"),
                            List.of("propeller"),
                            List.of("propeller", "wheel")
                        )
                    )
                ),
            CodeBlock.of(
                """
                final var builder = com.example._Vehicle.builder();

                generateEngine(builder, generator);

                switch ( generator.integer(3L, 0L).intValue() ) {
                  case 0: {
                    generateTread(builder, generator);
                    break;
                  }
                  case 1: {
                    generateWheel(builder, generator);
                    break;
                  }
                  case 2: {
                    generatePropeller(builder, generator);
                    break;
                  }
                  case 3: {
                    generatePropeller(builder, generator);
                    generateWheel(builder, generator);
                    break;
                  }
                };

                return builder.build();
                """
            )
        )
    );
  }

}
