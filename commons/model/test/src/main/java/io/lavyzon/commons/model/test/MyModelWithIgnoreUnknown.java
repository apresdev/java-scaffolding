package io.lavyzon.commons.model.test;

import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;

@Model(ignoreUnknown = true)
public interface MyModelWithIgnoreUnknown {

  @Nonnull
  String str();

}
