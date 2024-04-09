package io.lavyzon.commons.model.test;

import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Transient;

@Model
public interface MyTransientModel extends MyString {

  @Transient
  @Nonnull
  String transientProperty();

}
