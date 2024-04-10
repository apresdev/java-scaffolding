package dev.apres.scaffolding.rest;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface RestConfig extends Config {

  default int port() {
    return 8080;
  }

}
