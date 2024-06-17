package dev.apres.scaffolding.db.table;

import dev.apres.scaffolding.entity.MutableEntity;

/**
 * The base interface for any model that is stored in a table storage solution.  Includes all the required fields that every model must implement.
 *
 * @param <T> The type for the model identifier.
 */
public interface TableModel<T> extends MutableEntity {

}
