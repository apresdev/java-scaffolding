package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface AttributeNotExists extends ConditionalFunction {

  @Nonnull
  Attribute path();

}
