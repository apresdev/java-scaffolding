package dev.apres.scaffolding.serde.jackson.yaml;

import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;

public interface TestYamlComponent {

  @Yaml
  Serde yamlSerde();

}
