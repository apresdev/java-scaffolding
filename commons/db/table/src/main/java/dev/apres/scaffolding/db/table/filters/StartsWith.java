package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface StartsWith extends ConditionalFunction {

  @Nonnull
  Attribute path();

  @Nonnull
  Constant<String> substr();

}
