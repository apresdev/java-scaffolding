package dev.apres.scaffolding.model.test;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

public interface MyPolymorphicModel {

  @JacksonTypeInfo
  interface MyContract1 {

    @Nonnull
    String str1();

  }

  @JacksonTypeInfo
  interface MyContract2 {

    @Nonnull
    String str2();

  }

  @Model(typeIdentifier = "impl1")
  interface MyImpl1 extends MyContract1 {}

  @Model(typeIdentifier = "impl2")
  interface MyImpl2 extends MyContract1 {}

  @Model(typeIdentifier = "impl3")
  interface MyImpl3 extends MyContract1, MyContract2 {}

}
