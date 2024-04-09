package dev.apres.commons.rest;

import dev.apres.commons.config.Config;
import dev.apres.commons.model.annotation.Model;

@Model
public interface RestConfig extends Config {

  default int port() {
    return 8080;
  }

}
