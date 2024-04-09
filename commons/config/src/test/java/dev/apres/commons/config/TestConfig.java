package dev.apres.commons.config;

import dev.apres.commons.model.annotation.TestGeneratedModelObject;
import dev.apres.commons.serde.jackson.yaml.TestYamlSerializable;

public interface TestConfig<T> extends TestGeneratedModelObject<T>, TestYamlSerializable<T> {

  @Override
  default String[] equalsIgnoredFields() {
    return new String[] { "publisher" };
  }

}
