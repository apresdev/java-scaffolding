package dev.apres.scaffolding.model.test;

import javax.inject.Singleton;

import dagger.BindsInstance;
import dagger.Component;
import dagger.Component.Builder;

import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;

public interface BaseMyModelTest extends TestWithJacksonPolymorphism {

  default Serde serde() {
    return DaggerBaseMyModelTest_SerdeComponent.builder().dates(Dates.INSTANCE).build().serde();
  }

  @Singleton
  @Component(
      modules = {
          YamlModule.class,
          DefaultJacksonModule.class,
          _MyImpl1_Module.class,
          _MyImpl2_Module.class,
          _MyImpl3_Module.class
      }
  )
  interface SerdeComponent {

    @Yaml
    Serde serde();

    @Builder
    interface SerdeComponentBuilder {

      @BindsInstance
      SerdeComponentBuilder dates(Dates dates);

      SerdeComponent build();

    }

  }

}
