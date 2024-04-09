package dev.apres.commons.model.test;

import javax.annotation.Nonnull;

import dev.apres.commons.model.annotation.Model;

@Model(ignoreUnknown = true)
public interface MyModelWithIgnoreUnknown {

  @Nonnull
  String str();

}
