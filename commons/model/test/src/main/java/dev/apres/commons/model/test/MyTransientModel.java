package dev.apres.commons.model.test;

import javax.annotation.Nonnull;

import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Transient;

@Model
public interface MyTransientModel extends MyString {

  @Transient
  @Nonnull
  String transientProperty();

}
