package dev.apres.scaffolding.model.test;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;

@Model(ignore = { "str1", "str2" })
public interface MyModelWithIgnoredProperties {

  @Nonnull
  String str();

  @Nullable
  String str1();

  @Nullable
  String str2();

}
