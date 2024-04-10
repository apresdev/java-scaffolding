package dev.apres.scaffolding.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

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
