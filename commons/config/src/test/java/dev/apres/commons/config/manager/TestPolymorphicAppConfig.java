package dev.apres.commons.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.commons.config.AppConfig;
import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.serde.jackson.polymorphism.JacksonTypeInfo;

@Model
public interface TestPolymorphicAppConfig extends AppConfig {

  @Nonnull
  MyPolymorphicConfig cfg();

  @Nonnull
  List<MyPolymorphicConfig> list();

  @Nonnull
  Map<String, MyPolymorphicConfig> map();

  @JacksonTypeInfo
  interface MyPolymorphicConfig {

    @Nonnull
    String str();

    @Nullable
    MyPolymorphicConfig child();

  }

  @Model(typeIdentifier = "cfg1")
  interface MyConfig1 extends MyPolymorphicConfig {}

  @Model(typeIdentifier = "cfg2")
  interface MyConfig2 extends MyPolymorphicConfig {}

}
