package dev.apres.scaffolding.model.test;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Transient;

@Model
public interface MyTransientModel extends MyString {

  @Transient
  @Nonnull
  String transientProperty();

}
