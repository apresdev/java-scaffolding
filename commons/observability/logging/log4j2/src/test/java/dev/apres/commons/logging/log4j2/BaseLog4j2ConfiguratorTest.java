package dev.apres.scaffolding.logging.log4j2;

import com.google.common.truth.Truth;
import org.apache.logging.log4j.core.async.AsyncLoggerContextSelector;
import org.apache.logging.log4j.core.config.ConfigurationFactory;
import org.apache.logging.log4j.core.util.Constants;
import org.apache.logging.log4j.core.util.ShutdownCallbackRegistry;
import org.junit.jupiter.api.AfterEach;

import dev.apres.scaffolding.test.BaseTest;

class BaseLog4j2ConfiguratorTest extends BaseTest {

  /* default */ Log4j2Configurator configurator;

  @AfterEach
  void afterEachLog4j2() throws Exception {
    System.clearProperty(ShutdownCallbackRegistry.SHUTDOWN_HOOK_ENABLED);
    System.clearProperty(Constants.LOG4J_CONTEXT_SELECTOR);
    System.clearProperty(ConfigurationFactory.CONFIGURATION_FILE_PROPERTY);
    System.clearProperty(Log4j2Configurator.ALLOW_SYNC_LOGGER);
  }

  /* default */ void assertSystemProperties(String configFile) {
    Truth.assertThat(System.getProperty(ShutdownCallbackRegistry.SHUTDOWN_HOOK_ENABLED)).isEqualTo("false");
    Truth.assertThat(System.getProperty(Constants.LOG4J_CONTEXT_SELECTOR)).isEqualTo(AsyncLoggerContextSelector.class.getName());
    Truth.assertThat(System.getProperty(ConfigurationFactory.CONFIGURATION_FILE_PROPERTY)).isEqualTo(configFile);
  }

}
