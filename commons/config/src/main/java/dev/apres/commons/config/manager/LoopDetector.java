package dev.apres.commons.config.manager;

import java.util.List;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;

import dev.apres.commons.config.ConfigurationException;
import dev.apres.commons.message.SimpleMessage;
import dev.apres.commons.util.Check;

/* default */ class LoopDetector {

  private static final Joiner JOINER = Joiner.on(" -> ");

  private final List<String> loadedConfigurations = Lists.newArrayList();

  /* default */ LoopDetector() {
    super();
  }

  /* default */ LoopDetector(LoopDetector other) {
    super();
    loadedConfigurations.addAll(other.loadedConfigurations);
  }

  /* default */ void include(String configFile) {
    Check.that(!loadedConfigurations.contains(configFile))
        .otherwise(() -> SimpleMessage.of(
            "Potential configuration inclusion loop, {} is loaded multiple times: {} -> {}",
            configFile,
            JOINER.join(loadedConfigurations),
            configFile
        ), ConfigurationException::new);
    loadedConfigurations.add(configFile);
  }

}
