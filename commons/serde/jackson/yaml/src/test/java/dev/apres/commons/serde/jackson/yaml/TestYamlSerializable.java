package io.lavyzon.commons.serde.jackson.yaml;

import io.lavyzon.commons.date.TestDates;
import io.lavyzon.commons.log.LogAwareSingleton;
import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.serde.TestSerializable;
import io.lavyzon.commons.serde.jackson.polymorphism.TestWithJacksonPolymorphism;

public interface TestYamlSerializable<T> extends TestSerializable<T>, TestDates, TestWithJacksonPolymorphism {

  default TestYamlComponent yamlComponent() {
    return DaggerYamlSerdeTest_YamlComponent.create();
  }

  @Override
  default Serde serde() {
    return LogAwareSingleton.build(this::yamlComponent).yamlSerde();
  }

}
