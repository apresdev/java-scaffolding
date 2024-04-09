package dev.apres.scaffolding.config;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;

public interface TestConfig<T> extends TestGeneratedModelObject<T>, TestYamlSerializable<T> {

  @Override
  default String[] equalsIgnoredFields() {
    return new String[] { "publisher" };
  }

}
