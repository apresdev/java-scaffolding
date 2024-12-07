package dev.apres.scaffolding.rest.generator.schema;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import io.swagger.v3.oas.models.media.Schema;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.test.TestUtilities;

@SuppressWarnings({ "rawtypes", "unchecked" })
class SchemaCopierTest implements TestUtilities {

  @Test
  void testCopyNull() {
    Truth.assertThat(SchemaCopier.copy(null)).isNull();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("schemas")
  void testCopy(@Nonnull final String name, @Nonnull final Schema input) {
    final var output = SchemaCopier.copy(input);
    Truth.assertThat(output).isNotSameInstanceAs(input);
    Truth.assertThat(output).isEqualTo(input);
  }

  static Stream<Arguments> schemas() {
    return Stream.of(
        Arguments.of(
            "general",
            new Schema()
                .$id("my-id")
                .$comment("comment")
                .$vocabulary("newspeak")
                .$anchor("anchor")
                .$schema("schema")
                .$dynamicAnchor("dynamic-anchor")
                .name("name")
                .title("the title")
                .description("the description")
                ._const(123)
                .contentSchema(new Schema().type("integer"))
        ),
        Arguments.of(
            "$ref",
            new Schema()
                .$ref("name")
        ),
        Arguments.of(
            "string",
            new Schema()
                .type("string")
                .minLength(1)
                .maxLength(50)
                .pattern("[a-z]+")
        ),
        Arguments.of(
            "integer",
            new Schema()
                .type("integer")
                .minimum(BigDecimal.valueOf(1))
                .exclusiveMinimum(true)
                .exclusiveMaximum(false)
                .maximum(BigDecimal.valueOf(50))
                .multipleOf(BigDecimal.valueOf(5))
        ),
        Arguments.of(
            "formatted string",
            new Schema()
                .type("string")
                .format("email")
                ._default("john.doe@example.com")
        ),
        Arguments.of(
            "object",
            new Schema()
                .type("object")
                .required(List.of("foo", "bar"))
                .properties(
                    Map.of(
                        "foo", new Schema().type("string"),
                        "bar", new Schema().type("integer"),
                        "baz", new Schema().type("boolean")
                    )
                )
                .minProperties(1)
                .maxProperties(3)
                .unevaluatedProperties(new Schema().type("integer"))
                .additionalProperties(new Schema().type("number"))
        ),
        Arguments.of(
            "array",
            new Schema()
                .type("array")
                .items(
                    new Schema().type("integer")
                )
                .minItems(1)
                .maxItems(3)
                .unevaluatedItems(new Schema().type("integer"))
                .additionalItems(new Schema().type("number"))
        ),
        Arguments.of(
            "anyOf",
            new Schema()
                .anyOf(List.of(new Schema().type("string"), new Schema().type("number")))
        ),
        Arguments.of(
            "allOf",
            new Schema()
                .allOf(List.of(new Schema().type("string"), new Schema().type("number")))
        ),
        Arguments.of(
            "oneOf",
            new Schema()
                .oneOf(List.of(new Schema().type("string"), new Schema().type("number")))
        ),
        Arguments.of(
            "not",
            new Schema()
                .not(new Schema().type("number"))
        ),
        Arguments.of(
            "contains",
            new Schema()
                .contains(new Schema().type("string"))
        ),
        Arguments.of(
            "if-then-else",
            new Schema()
                ._if(new Schema().type("string"))
                .then(new Schema().type("integer"))
                ._else(new Schema().type("number"))
        ),
        Arguments.of(
            "examples",
            new Schema()
                .type("string")
                .example("foo")
                .examples(List.of("bar", "baz"))
        ),
        Arguments.of(
            "extensions",
            new Schema()
                .extensions(
                    Map.of(
                        "x-apres-calculated", false,
                        "x-apres-createable", true
                    )
                )
        )

    );
  }

}
