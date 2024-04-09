package io.lavyzon.commons.config;

import io.lavyzon.commons.model.annotation.TestGeneratedModelObject;
import io.lavyzon.commons.serde.jackson.yaml.TestYamlSerializable;

public interface TestConfig<T> extends TestGeneratedModelObject<T>, TestYamlSerializable<T> {

  @Override
  default String[] equalsIgnoredFields() {
    return new String[] { "publisher" };
  }

}
