package dev.apres.scaffolding.model.test;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Secret;

public interface MySecrets extends MyString {

  @Model
  interface MySecret extends MyString {

    @Secret
    @Nonnull
    String secret();

  }

  @Model(secretMask = "<redacted>")
  interface MyCustomSecret extends MySecret {}

}
