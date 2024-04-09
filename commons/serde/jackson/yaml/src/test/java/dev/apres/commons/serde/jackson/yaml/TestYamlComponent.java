package dev.apres.commons.serde.jackson.yaml;

import dev.apres.commons.serde.Serde;
import dev.apres.commons.serde.jackson.yaml.YamlModule.Yaml;

public interface TestYamlComponent {

  @Yaml
  Serde yamlSerde();

}
