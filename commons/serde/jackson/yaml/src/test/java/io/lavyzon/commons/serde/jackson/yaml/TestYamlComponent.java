package io.lavyzon.commons.serde.jackson.yaml;

import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.serde.jackson.yaml.YamlModule.Yaml;

public interface TestYamlComponent {

  @Yaml
  Serde yamlSerde();

}
