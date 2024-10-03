package dev.apres.scaffolding.db.table;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * A {@link TableChangeEvent} represents a mutation event that has occurred within a given table source.
 */
@Model
public interface TableChangeEvent {

  /**
   * The event types.
   */
  enum Action {
    /** An item was created. */
    CREATE,
    /** An item was updated. */
    UPDATE,
    /** An item was deleted. */
    DELETE
  }

  /**
   * The entity name.
   *
   * @return The entity name.
   */
  @Nonnull
  EntityName entity();

  /**
   * The item columns.
   *
   * @return The item columns.
   */
  @Nonnull
  Map<String, Object> columns();

  /**
   * The type of event.
   *
   * @return The type of event.
   */
  @Nonnull
  Action action();

}
