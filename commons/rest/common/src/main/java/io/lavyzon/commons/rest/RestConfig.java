package io.lavyzon.commons.rest;

import io.lavyzon.commons.config.Config;
import io.lavyzon.commons.model.annotation.Model;

@Model
public interface RestConfig extends Config {

  default int port() {
    return 8080;
  }

}
