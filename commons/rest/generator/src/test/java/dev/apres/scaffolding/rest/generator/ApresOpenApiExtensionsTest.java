package dev.apres.scaffolding.rest.generator;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import io.swagger.v3.oas.models.media.Schema;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.entity.OwnershipType;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.TestUtilities;
import dev.apres.scaffolding.type.TypeException;

@SuppressWarnings("unchecked")
class ApresOpenApiExtensionsTest implements TestUtilities {

  @Test
  void testOwnershipType() {
    Truth.assertThat(
        ApresOpenApiExtensions.ownershipType(
            new Schema<>()
        )
    ).isEqualTo(OwnershipType.Global);

    Truth.assertThat(
        ApresOpenApiExtensions.ownershipType(
            new Schema<>().extensions(Map.of())
        )
    ).isEqualTo(OwnershipType.Global);

    Truth.assertThat(
        ApresOpenApiExtensions.ownershipType(
            new Schema<>().extensions(Map.of("x-apres-ownership", "global"))
        )
    ).isEqualTo(OwnershipType.Global);

    Truth.assertThat(
        ApresOpenApiExtensions.ownershipType(
            new Schema<>().extensions(Map.of("x-apres-ownership", "tenant"))
        )
    ).isEqualTo(OwnershipType.Tenant);

    Truth.assertThat(
        ApresOpenApiExtensions.ownershipType(
            new Schema<>().extensions(Map.of("x-apres-ownership", "user"))
        )
    ).isEqualTo(OwnershipType.User);

    Truth.assertThat(
        ApresOpenApiExtensions.ownershipType(
            new Schema<>().extensions(Map.of("x-apres-ownership", 123))
        )
    ).isEqualTo(OwnershipType.Global);

  }

  @Test
  void testOwnershipTypeInvalid() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> ApresOpenApiExtensions.ownershipType(
            new Schema<>().extensions(Map.of("x-apres-ownership", "invalid"))
        )
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("invalid ownership type invalid");
  }

  @Test
  void testCreateable() {
    Truth.assertThat(
        ApresOpenApiExtensions.createable(
            new Schema<>()
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.createable(
            new Schema<>().extensions(Map.of())
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.createable(
            new Schema<>().extensions(Map.of("x-apres-createable", true))
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.createable(
            new Schema<>().extensions(Map.of("x-apres-createable", false))
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.createable(
            new Schema<>().extensions(Map.of("x-apres-createable", 123))
        )
    ).isEqualTo(true);
  }

  @Test
  void testUpdateable() {
    Truth.assertThat(
        ApresOpenApiExtensions.updateable(
            new Schema<>()
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.updateable(
            new Schema<>().extensions(Map.of())
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.updateable(
            new Schema<>().extensions(Map.of("x-apres-updateable", true))
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.updateable(
            new Schema<>().extensions(Map.of("x-apres-updateable", false))
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.updateable(
            new Schema<>().extensions(Map.of("x-apres-updateable", 123))
        )
    ).isEqualTo(true);
  }

  @Test
  void testDeleteable() {
    Truth.assertThat(
        ApresOpenApiExtensions.deleteable(
            new Schema<>()
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.deleteable(
            new Schema<>().extensions(Map.of())
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.deleteable(
            new Schema<>().extensions(Map.of("x-apres-deleteable", true))
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.deleteable(
            new Schema<>().extensions(Map.of("x-apres-deleteable", false))
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.deleteable(
            new Schema<>().extensions(Map.of("x-apres-deleteable", 123))
        )
    ).isEqualTo(true);
  }

  @Test
  void testCalculated() {
    Truth.assertThat(
        ApresOpenApiExtensions.calculated(
            new Schema<>()
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.calculated(
            new Schema<>().extensions(Map.of())
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.calculated(
            new Schema<>().extensions(Map.of("x-apres-calculated", true))
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.calculated(
            new Schema<>().extensions(Map.of("x-apres-calculated", false))
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.calculated(
            new Schema<>().extensions(Map.of("x-apres-calculated", 123))
        )
    ).isEqualTo(false);
  }

  @Test
  void testDataClassification() {
    Truth.assertThat(
        ApresOpenApiExtensions.dataClassification(
            new Schema<>()
        )
    ).isEqualTo("");

    Truth.assertThat(
        ApresOpenApiExtensions.dataClassification(
            new Schema<>().extensions(Map.of())
        )
    ).isEqualTo("");

    Truth.assertThat(
        ApresOpenApiExtensions.dataClassification(
            new Schema<>().extensions(Map.of("x-apres-data-classification", "normal"))
        )
    ).isEqualTo("normal");

    Truth.assertThat(
        ApresOpenApiExtensions.dataClassification(
            new Schema<>().extensions(Map.of("x-apres-data-classification", 123))
        )
    ).isEqualTo("");

  }

  @Test
  void testSensitive() {
    Truth.assertThat(
        ApresOpenApiExtensions.sensitive(
            new Schema<>()
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.sensitive(
            new Schema<>().extensions(Map.of())
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.sensitive(
            new Schema<>().extensions(Map.of("x-apres-data-classification", "normal"))
        )
    ).isEqualTo(false);

    Truth.assertThat(
        ApresOpenApiExtensions.sensitive(
            new Schema<>().extensions(Map.of("x-apres-data-classification", "sensitive"))
        )
    ).isEqualTo(true);

    Truth.assertThat(
        ApresOpenApiExtensions.sensitive(
            new Schema<>().extensions(Map.of("x-apres-data-classification", 132))
        )
    ).isEqualTo(false);
  }

  @Test
  void testRequiresOneOf() throws IOException {
    Truth.assertThat(
        ApresOpenApiExtensions.requiresOneOf(
            new Schema<>()
        )
    ).isEmpty();

    Truth.assertThat(
        ApresOpenApiExtensions.requiresOneOf(
            new Schema<>().extensions(Map.of())
        )
    ).isEmpty();

    Truth.assertThat(
        ApresOpenApiExtensions.requiresOneOf(
            new Schema<>().extensions(Map.of("x-apres-requires-one-of", List.of(List.of("foo"), List.of("bar"))))
        )
    ).isEqualTo(List.of(List.of("foo"), List.of("bar")));

    Truth.assertThat(
        ApresOpenApiExtensions.requiresOneOf(
            new Schema<>().extensions(Map.of("x-apres-requires-one-of", 123))
        )
    ).isEmpty();

    final var cause = assertThrows(
        TypeException.class,
        () ->
            ApresOpenApiExtensions.requiresOneOf(
                new Schema<>().extensions(Map.of("x-apres-requires-one-of", List.of(123)))
            )
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("Can't cast object of type class java.lang.Integer (123) to STRING[]");
  }

  @Test
  void testExamples() {

    Truth.assertThat(
        ApresOpenApiExtensions.examples(
            new Schema<>()
        )
    ).isNull();

    Truth.assertThat(
        ApresOpenApiExtensions.examples(
            new Schema<>().extensions(Map.of())
        )
    ).isNull();

    Truth.assertThat(
        ApresOpenApiExtensions.examples(
            new Schema<>().extensions(Map.of("x-apres-examples", List.of(1, 2, 3)))
        )
    ).isEqualTo(List.of(1, 2, 3));

    Truth.assertThat(
        ApresOpenApiExtensions.examples(
            new Schema<>().extensions(Map.of("x-apres-examples", List.of("a", "b", "c")))
        )
    ).isEqualTo(List.of("a", "b", "c"));

    Truth.assertThat(
        ApresOpenApiExtensions.examples(
            new Schema<>().extensions(Map.of("x-apres-examples", 123))
        )
    ).isNull();
  }

  @Test
  void testNullSchema() {
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.ownershipType(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.createable(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.updateable(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.deleteable(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.calculated(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.dataClassification(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.sensitive(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.examples(null));
    assertThrows(InvalidArgumentException.class, () -> ApresOpenApiExtensions.requiresOneOf(null));
  }

}
