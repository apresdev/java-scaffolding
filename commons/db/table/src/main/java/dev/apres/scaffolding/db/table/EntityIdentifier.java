package dev.apres.scaffolding.db.table;

import java.util.regex.Pattern;
import javax.annotation.Nonnull;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import org.immutables.value.Value;

import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;

/**
 * An EntityIdentifier is used to represent a named entity identifier in a table storage solution, such as DynamoDB.
 *
 * <p>The single table design prescribes that a service should use a single table for the entire service, end such leverage naming conventions
 * amongst the item identifiers to define the record types.  For example an item with the key "Contact:123" is a contact, whereas an item with the key
 * "Account:123" is an account.</p>
 *
 * <p>The EntityIdentifier therefore attempts to describe the key state as an "entity" and an "identifier" separated by a well known separator
 * character ":".</p>
 *
 * <p>Note, some CSP table implementations have limitations on the characters that are permitted in the key values. As such, we will ensure that any
 * separator characters we use do not conflict with these rules, nor will the allowable values for entity names or entity identifiers.  This is based
 * on the known character restrictions from DynamoDB, Azure Table, and GCP Big Table.
 * <h3>
 * <a href="https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/ServiceQuotas.html#limits-partition-sort-keys/">DynamoDB</a>
 * </h3>
 * <ul>
 *      <li>
 *          <h4>Partition key length</h4>
 *          <p>The minimum length of a partition key value is 1 byte. The maximum length is 2048 bytes.</p>
 *      </li>
 *      <li>
 *          <h4>Partition key values</h4>
 *          <p>There is no practical limit on the number of distinct partition key values, for tables or for secondary indexes.</p>
 *      </li>
 *      <li>
 *          <h4>Sort key length</h4>
 *          <p>The minimum length of a sort key value is 1 byte. The maximum length is 1024 bytes.</p>
 *      </li>
 *      <li>
 *          <h4>Sort key values</h4>
 *          <p>In general, there is no practical limit on the number of distinct sort key values per partition key value.</p>
 *      </li>
 * </ul>
 *
 * <h3>
 *     <a href="https://learn.microsoft.com/en-us/rest/api/storageservices/Understanding-the-Table-Service-Data-Model#characters-disallowed-in-key-fields">Azure</a>
 * </h3>
 * The following characters are not allowed in values for the PartitionKey and RowKey properties:
 * <ul>
 *      <li>The forward slash (/) character</li>
 *      <li>The backslash (\) character</li>
 *      <li>The number sign (#) character</li>
 *      <li>The question mark (?) character</li>
 *      <li>Control characters from U+0000 to U+001F, including:</li>
 *          <ul>
 *              <li>The horizontal tab (\t) character</li>
 *              <li>The linefeed (\n) character</li>
 *              <li>The carriage return (\r) character</li>
 *          </ul>
 *      <li>Control characters from U+007F to U+009F</li>
 * </ul>
 * </p>
 */
@Model
public interface EntityIdentifier {

  /**
   * The expected number of parts in an {@link EntityIdentifier} when split on the {@code ID_SEPARATOR}.
   */
  int EXPECTED_PART_COUNT = 2;
  /**
   * The forward slash character "/".
   */
  @VisibleForTesting
  String FORWARD_SLASH = "/";

  /**
   * The backwards slash character "\".
   */
  @VisibleForTesting
  String BACKSLASH = String.valueOf((char) 92);
  /**
   * The number sign character "#".
   */
  @VisibleForTesting
  String NUMBER_SIGN = "#";
  /**
   * The question mark character "?".
   */
  @VisibleForTesting
  String QUESTION_MARK = "?";
  /**
   * The known bad control codes.
   */
  @VisibleForTesting
  String CONTROL_CHARACTERS = "\\x00-\\x1F\\x7F-\\x9F";
  /**
   * The separator character used to separate entity names from identifiers.
   */
  @VisibleForTesting
  String ID_SEPARATOR = ":";
  /**
   * The regular expression used to validate entity names and identifiers.
   */
  @VisibleForTesting
  String INVALID_CHARACTERS = "[^"
                              + FORWARD_SLASH
                              + BACKSLASH + BACKSLASH // Note, double backslash for escaping purposes.
                              + NUMBER_SIGN
                              + QUESTION_MARK
                              + CONTROL_CHARACTERS
                              + ID_SEPARATOR
                              + TableKey.KEY_SEPARATOR
                              + "]+";
  @VisibleForTesting
  Pattern PART_PATTERN = Pattern.compile(INVALID_CHARACTERS);

  /**
   * The entity name (e.g. contact, account, opportunity, etc.).
   */
  @Nonnull
  EntityName entity();

  /**
   * The unique identifier of the entity instance.
   */
  @Nonnull
  String identifier();

  @Model.ToString
  default String dotoString() {
    return CaseFormats.toPascalCase(this.entity().name()) + ID_SEPARATOR + this.identifier();
  }

  @Value.Check
  default void check() {
    Check.matches(PART_PATTERN, this.entity().name(), "entity");
    Check.matches(PART_PATTERN, this.identifier(), "identifier");
  }

  /**
   * Parses an entity identifier string.
   *
   * <p>The format is expected to be [entity][separator][identifier].  For example contact:123</p>
   *
   * @param value The entity identifier string.
   * @return the parse entity identifier
   * @throws java.lang.IllegalArgumentException if a parsing error occurs.
   */
  static EntityIdentifier parse(@Nonnull final String value) {
    Check.notNull(value, "value");

    final var parts = Splitter.on(ID_SEPARATOR).splitToList(value);

    // Validate the parts count
    if (parts.size() != EXPECTED_PART_COUNT) {
      throw new IllegalArgumentException(
          "entity identifier had incorrect part count, expected 2, actual " + parts.size());
    }

    return _EntityIdentifier.builder()
        .entity(
            _EntityName.builder()
                .name(parts.get(0))
                .build()
        )
        .identifier(parts.get(1))
        .build();
  }

  static String prefix(@Nonnull final EntityName entityName) {
    Check.notNull(entityName, "entityName");
    return entityName.name() + ID_SEPARATOR;
  }

  static <T> EntityIdentifier of(@Nonnull final String entityName, @Nonnull final String identifier) {
    return _EntityIdentifier.builder()
        .entity(_EntityName.builder().name(entityName).build())
        .identifier(identifier)
        .build();
  }

  static <T> EntityIdentifier of(@Nonnull final Class<T> clazz, @Nonnull final String identifier) {
    return _EntityIdentifier.builder()
        .entity(EntityName.fromClass(clazz))
        .identifier(identifier)
        .build();
  }

  static <D, T extends Identifiable<D>> EntityIdentifier of(@Nonnull final Class<T> clazz, @Nonnull final Identifiable<D> identifier) {
    return _EntityIdentifier.builder()
        .entity(EntityName.fromClass(clazz))
        .identifier(identifier.id().toString())
        .build();
  }

}
