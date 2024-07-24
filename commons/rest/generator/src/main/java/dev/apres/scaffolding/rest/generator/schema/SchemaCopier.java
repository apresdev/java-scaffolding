package dev.apres.scaffolding.rest.generator.schema;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.swagger.v3.oas.models.media.Schema;

/**
 * The swagger implementation of Schema is kind of crappy.  Ideally schemas would be immutable objects. Unfortunately they are not.  As such I am
 * creating a safe-copier of {@link Schema} objects to help guard against potential side-effects of sharing our mutating Schema objects.
 */
@SuppressWarnings({ "rawtypes", "unchecked", "PMD.ReturnEmptyCollectionRatherThanNull" })
public final class SchemaCopier {

  private SchemaCopier() {
    throw new AssertionError();
  }

  /**
   * Creates a copy of a {@link Schema} object.
   *
   * @param schema the object to copy.
   * @return the copied {@link Schema} object.
   */
  @Nullable
  public static Schema copy(@Nullable final Schema schema) {
    if (null == schema) {
      return null;
    }

    return new Schema()
        // General keywords
        .type(schema.getType())
        .name(schema.getName())
        .title(schema.getTitle())
        .description(schema.getDescription())
        .readOnly(schema.getReadOnly())
        .writeOnly(schema.getWriteOnly())
        ._enum(copyList(schema.getEnum()))
        .$id(schema.get$id())
        .$comment(schema.get$comment())
        .$vocabulary(schema.get$vocabulary())
        .$anchor(schema.get$anchor())
        .$dynamicAnchor(schema.get$dynamicAnchor())
        .$ref(schema.get$ref())
        .$schema(schema.get$schema())
        .nullable(schema.getNullable())
        .example(schema.getExample())
        .examples(copyList(schema.getExamples()))

        // String keywords
        .format(schema.getFormat())
        .minLength(schema.getMinLength())
        .maxLength(schema.getMaxLength())
        .pattern(schema.getPattern())

        // Number keywords
        .minimum(schema.getMinimum())
        .maximum(schema.getMaximum())
        .exclusiveMinimum(schema.getExclusiveMinimum())
        .exclusiveMaximum(schema.getExclusiveMaximum())
        .multipleOf(schema.getMultipleOf())

        // Object keywords.
        .properties(copySchemaMap(schema.getProperties()))
        .required(copyList(schema.getRequired()))
        .patternProperties(copySchemaMap(schema.getPatternProperties()))
        .additionalProperties(schema.getAdditionalProperties())
        .unevaluatedProperties(copy(schema.getUnevaluatedProperties()))
        .minProperties(schema.getMinProperties())
        .maxProperties(schema.getMaxProperties())
        .propertyNames(copy(schema.getPropertyNames()))

        // Array keywords.
        .items(copy(schema.getItems()))
        .additionalItems(copy(schema.getAdditionalItems()))
        .unevaluatedItems(copy(schema.getUnevaluatedItems()))
        .minItems(schema.getMinItems())
        .maxItems(schema.getMaxItems())

        // Miscellaneous keywords.
        .anyOf(copySchemaList(schema.getAnyOf()))
        .allOf(copySchemaList(schema.getAllOf()))
        .oneOf(copySchemaList(schema.getOneOf()))
        ._default(schema.getDefault())
        ._const(schema.getConst())
        ._if(copy(schema.getIf()))
        .then(copy(schema.getThen()))
        ._else(copy(schema.getElse()))
        .not(copy(schema.getNot()))

        .contains(copy(schema.getContains()))
        .contentSchema(copy(schema.getContentSchema()))

        .extensions(copyMap(schema.getExtensions()));
  }

  @Nullable
  private static <T> List<T> copyList(@Nullable final List<T> input) {
    if (null == input) {
      return null;
    }
    return Lists.newArrayList(input);
  }

  @Nullable
  private static <K, V> Map<K, V> copyMap(@Nullable final Map<K, V> input) {
    if (null == input) {
      return null;
    }
    return Maps.newLinkedHashMap(input);
  }

  @Nullable
  private static List<Schema> copySchemaList(@Nullable final List<Schema> input) {
    if (null == input) {
      return null;
    }
    return input.stream()
        .map(SchemaCopier::copy)
        .toList();
  }

  @Nullable
  private static Map<String, Schema> copySchemaMap(@Nullable final Map<String, Schema> input) {
    if (null == input) {
      return null;
    }

    return input.entrySet().stream()
        .collect(
            Collectors.toMap(
                Entry::getKey,
                entry -> copy(entry.getValue())
            )
        );
  }

}
