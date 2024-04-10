package dev.apres.scaffolding.serde.jackson.yaml;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.TestSerializable;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;

public interface TestYamlSerializable<T> extends TestSerializable<T>, TestDates, TestWithJacksonPolymorphism {

  default TestYamlComponent yamlComponent() {
    return DaggerYamlSerdeTest_YamlComponent.create();
  }

  @Override
  default Serde serde() {
    return LogAwareSingleton.build(this::yamlComponent).yamlSerde();
  }

}
