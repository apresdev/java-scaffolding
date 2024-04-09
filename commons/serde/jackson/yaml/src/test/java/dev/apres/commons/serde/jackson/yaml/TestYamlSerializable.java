package dev.apres.commons.serde.jackson.yaml;

import dev.apres.commons.date.TestDates;
import dev.apres.commons.log.LogAwareSingleton;
import dev.apres.commons.serde.Serde;
import dev.apres.commons.serde.TestSerializable;
import dev.apres.commons.serde.jackson.polymorphism.TestWithJacksonPolymorphism;

public interface TestYamlSerializable<T> extends TestSerializable<T>, TestDates, TestWithJacksonPolymorphism {

  default TestYamlComponent yamlComponent() {
    return DaggerYamlSerdeTest_YamlComponent.create();
  }

  @Override
  default Serde serde() {
    return LogAwareSingleton.build(this::yamlComponent).yamlSerde();
  }

}
