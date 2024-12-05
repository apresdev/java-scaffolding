package dev.apres.scaffolding.rest.generator;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.collection.Lists;
import dev.apres.scaffolding.entity.OwnershipType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Classes;

@SuppressWarnings({ "PMD.LongVariable" })
public final class ApresOpenApiExtensions {

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Entity constants
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  /**
   * The extension indicating the resource ownership model for a given entity.
   */
  private static final String X_APRES_OWNERSHIP = "x-apres-ownership";
  /**
   * The extension indicating the resource ownership model for a given entity.
   */
  private static final String X_APRES_CREATEABLE = "x-apres-createable";
  /**
   * The extension indicating the resource ownership model for a given entity.
   */
  private static final String X_APRES_UPDATEABLE = "x-apres-updateable";
  /**
   * The extension indicating the resource ownership model for a given entity.
   */
  private static final String X_APRES_DELETEABLE = "x-apres-deleteable";

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Property constants
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  /**
   * The extension indicating if a property on a model is a calculated field.
   */
  private static final String X_APRES_CALCULATED = "x-apres-calculated";
  /**
   * The extension including a list of common examples.
   */
  private static final String X_APRES_EXAMPLES = "x-apres-examples";

  /**
   * The extension including a list of common examples.
   */
  private static final String X_APRES_REQUIRES_ONE_OF = "x-apres-requires-one-of";

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Data classification constants
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  /**
   * The extension indicating the data classification level for a given property.
   */
  private static final String X_APRES_DATA_CLASSIFICATION = "x-apres-data-classification";

  /**
   * The data classification level that indicates that a property is sensitive.
   */
  private static final String DATA_CLASSIFICATION_SENSITIVE = "sensitive";

  private ApresOpenApiExtensions() {
    throw new AssertionError();
  }

  /**
   * Returns the {@link OwnershipType} for the current schema, based on the value of the "x-apres-ownership" extension.  Defaults to
   * {@link OwnershipType#Global} if not present.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return the ownership type of the entity.
   */
  @Nonnull
  public static <T> OwnershipType ownershipType(@Nonnull final Schema<T> schema) {
    return getExtension(X_APRES_OWNERSHIP, String.class, schema)
        .map(OwnershipType::from)
        .orElse(OwnershipType.Global);
  }

  /**
   * Returns the flag indicating if the schema is sensitive.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return the list of required oneOf scenarios, or any empty list if not present.
   */
  @SuppressWarnings("unchecked")
  public static <T> List<List<String>> requiresOneOf(@Nonnull final Schema<T> schema) {
    final var requiresOneOf = getExtension(X_APRES_REQUIRES_ONE_OF, List.class, schema).orElse(List.of());
    if (requiresOneOf.isEmpty()) {
      return List.of();
    }

    for (var scenario : requiresOneOf) {
      Lists.cast(String.class, Classes.cast(List.class, scenario));
    }

    return List.copyOf(requiresOneOf);
  }

  @SuppressWarnings("unchecked")
  @Nullable
  public static <T> List<T> examples(@Nonnull final Schema<T> schema) {
    return getExtension(X_APRES_EXAMPLES, List.class, schema).orElse(null);
  }

  /**
   * Returns flag indicating if the entity is createable in the system.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return false if and only if the "x-apres-createable" extension is present and is set to false
   */
  public static <T> boolean createable(@Nonnull final Schema<T> schema) {
    return getExtension(X_APRES_CREATEABLE, Boolean.class, schema).orElse(true);
  }

  /**
   * Returns flag indicating if the entity is updateable in the system.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return false if and only if the "x-apres-updateable" extension is present and is set to false
   */
  public static <T> boolean updateable(@Nonnull final Schema<T> schema) {
    return getExtension(X_APRES_UPDATEABLE, Boolean.class, schema).orElse(true);
  }

  /**
   * Returns flag indicating if the entity is deleteable in the system.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return false if and only if the "x-apres-deleteable" extension is present and is set to false
   */
  public static <T> boolean deleteable(@Nonnull final Schema<T> schema) {
    return getExtension(X_APRES_DELETEABLE, Boolean.class, schema).orElse(true);
  }

  /**
   * Returns flag indicating if the property is calculated.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return true if and only if the "x-apres-calculated" extension is present and is set to true
   */
  public static <T> boolean calculated(@Nonnull final Schema<T> schema) {
    return getExtension(X_APRES_CALCULATED, Boolean.class, schema).orElse(false);
  }

  /**
   * Returns the data classification level of the schema.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return the data classification level of the schema.
   */
  @Nonnull
  public static <T> String dataClassification(@Nonnull final Schema<T> schema) {
    return getExtension(X_APRES_DATA_CLASSIFICATION, String.class, schema).orElse("");
  }

  /**
   * Returns the flag indicating if the schema is sensitive.
   *
   * @param schema The schema to evaluate.
   * @param <T> the schema type
   * @return true if and only if the "x-apres-data-classification" extension is present and is equal to "sensitive".
   */
  public static <T> boolean sensitive(@Nonnull final Schema<T> schema) {
    return DATA_CLASSIFICATION_SENSITIVE.equalsIgnoreCase(dataClassification(schema));
  }

  @SuppressWarnings({ "unchecked", "ConstantValue" })
  @Nonnull
  private static <T, S> Optional<T> getExtension(@Nonnull final String name, @Nonnull final Class<T> expected, @Nonnull final Schema<S> schema) {
    Check.that(schema != null)
        .otherwise(() -> SimpleMessage.of("could not look up extension {}, schema is null", name));

    final var extensions = schema.getExtensions();
    if (null == extensions) {
      return Optional.empty();
    }

    final var value = extensions.get(name);
    if (null == value) {
      return Optional.empty();
    }

    if (!expected.isAssignableFrom(value.getClass())) {
      return Optional.empty();
    }

    return Optional.ofNullable((T) extensions.get(name));
  }

}
