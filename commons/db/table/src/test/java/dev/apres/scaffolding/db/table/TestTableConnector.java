package dev.apres.scaffolding.db.table;

import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.Truth;

import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.property.PropertyBasedObject;

/**
 * A collection of helper classes for writing integration tests that depend on table data.
 */
public interface TestTableConnector {

  /**
   * Returns the current tenant identifier.
   *
   * @return the current tenant identifier.
   */
  String tenant();

  /**
   * Returns the current user identifier.
   *
   * @return the current user identifier.
   */
  String user();

  /**
   * Looks up a {@link TableDbConnector} based on a given source.
   *
   * @param source The table source.
   * @return the {@link TableDbConnector} for the given source, or null if the source is not known to the test harness.
   */
  @Nullable
  TableDbConnector connector(@Nonnull String source);

  /**
   * Creates an item directly in a {@link TableDbConnector}.
   *
   * @param source The table source.
   * @param outputClass The type of output entity that is being created.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @param inputClass The type of input entity that is being created.
   * @param item The input data for the model.
   * @param idProvider The identifier profider function
   * @return the newly created model.
   */
  default <InputT extends PropertyBasedObject<InputT>, IdentifierT, OutputT extends Createable> OutputT createTableItem(
      @Nonnull final String source,
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item,
      @Nonnull final Function<InputT, IdentifierT> idProvider
  ) {

    // Look up the test table connector for the given source.
    final var connector = connector(source);
    Truth.assertWithMessage(
            Messages.format("expected a table connector at source {}", source)
        )
        .that(connector)
        .isNotNull();

    // Create the item directly in the table.
    final var output = Objects.requireNonNull(connector(source)).create(
        outputClass,
        collection,
        inputClass,
        item,
        idProvider
    );
    Truth.assertWithMessage("expected item to have been created")
        .that(output)
        .isNotNull();

    // Return the newly created item.
    return output;

  }

  /**
   * Purges a collection in a {@link TableDbConnector}.
   *
   * @param source The table source.
   * @param entityClass The type of output entity that is being created.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   */
  default <IdentifierT, OutputT extends Deleteable & Identifiable<IdentifierT>> void purgeCollection(
      @Nonnull final String source,
      @Nonnull final Class<OutputT> entityClass,
      @Nonnull final TableKey collection
  ) {

    // Look up the test table connector for the given source.
    final var connector = connector(source);
    Truth.assertWithMessage(
            Messages.format("expected a table connector at source {}", source)
        )
        .that(connector)
        .isNotNull();

    Objects.requireNonNull(connector)
        .list(entityClass, collection, null, null)
        .data()
        .forEach(item -> connector.delete(entityClass, item.id().toString(), collection));
  }

}
