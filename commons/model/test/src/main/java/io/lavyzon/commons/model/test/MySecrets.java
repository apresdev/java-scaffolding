package io.lavyzon.commons.model.test;

import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Secret;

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
