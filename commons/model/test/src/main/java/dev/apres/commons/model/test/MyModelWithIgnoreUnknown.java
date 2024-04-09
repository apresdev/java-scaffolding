package dev.apres.scaffolding.model.test;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model(ignoreUnknown = true)
public interface MyModelWithIgnoreUnknown {

  @Nonnull
  String str();

}
