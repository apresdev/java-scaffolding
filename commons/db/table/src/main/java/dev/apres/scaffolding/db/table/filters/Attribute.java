package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * An {@link Operand} that represents a top-level attribute name, such as Id, Title, Description, or ProductCategory or a document path that
 * references a nested attribute.
 */
@Model
public interface Attribute extends Operand {

  /**
   * The path to the attribute value.
   *
   * @return The path to the attribute value.
   */
  @Nonnull
  String path();

}
