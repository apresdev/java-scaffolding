package dev.apres.scaffolding.db.table;

import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;

import com.google.common.base.Splitter;
import com.google.common.collect.Streams;
import org.immutables.value.Value;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.util.Check;

/**
 * A TableKey is a collection of one or more {@link EntityIdentifier}s which represent either a partition key or sort key within a given table.
 *
 * <p>It is expected that sort keys will have a single {@link EntityIdentifier}, which partition keys will contain one or more
 * {@link EntityIdentifier}s.</p>
 *
 * <p>The ordering is expected to follow the composition structure of the entity model.  For example, lets say we have an entity model such that all
 * contacts belong to a given account, and all accounts belong to a given tenant.  Then a contact would have a partition key of tenant > account, and
 * a sort key of contact.  As such the partition key would have two entity identifiers "Tenant:ABC" and "Account:XYZ", in that order.</p>
 */
@Model
public interface TableKey {

  /**
   * The separator character used to separate {@link EntityIdentifier}s in a table key string.
   */
  String KEY_SEPARATOR = "|";

  /**
   * The collection of ordered {@link EntityIdentifier}s that make up the key.
   */
  @Nonnull
  List<EntityIdentifier> entities();

  @Value.Check
  default void check() {
    Check.notEmpty(this.entities(), "entities");
  }

  @Model.ToString
  default String doToString() {
    return this.entities()
        .stream()
        .map(EntityIdentifier::toString)
        .collect(Collectors.joining(KEY_SEPARATOR));
  }

  /**
   * Parses a string as a {@link TableKey}.
   *
   * @param value The string value to parse.
   * @return the parsed {@link TableKey}.
   */
  static TableKey parse(@Nonnull final String value) {
    Check.notNull(value, "value");

    final _TableKey.Builder builder = _TableKey.builder();

    Streams.stream(Splitter.on(KEY_SEPARATOR).split(value))
        .map(EntityIdentifier::parse)
        .forEach(builder::addEntity);

    return builder.build();
  }

}
