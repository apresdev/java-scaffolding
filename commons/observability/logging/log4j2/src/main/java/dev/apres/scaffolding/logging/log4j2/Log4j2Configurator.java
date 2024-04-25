package dev.apres.scaffolding.logging.log4j2;

import java.lang.reflect.Field;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.annotations.VisibleForTesting;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.async.AsyncLogger;
import org.apache.logging.log4j.core.async.AsyncLoggerContextSelector;
import org.apache.logging.log4j.core.config.ConfigurationFactory;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.util.Constants;
import org.apache.logging.log4j.core.util.ShutdownCallbackRegistry;
import org.apache.logging.slf4j.Log4jLogger;
import org.slf4j.Logger;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.Logs;
import dev.apres.scaffolding.log.Logs.FirstLogger;
import dev.apres.scaffolding.logging.LogConfigurator;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Resources;

@Singleton
/* default */ class Log4j2Configurator implements LogConfigurator {

  private static final String LOG4J2_YAML_CONFIG = "log4j2.yaml";
  private static final String DEFAULT_YAML_CONFIG = "default_log4j2.yaml";
  /* default */ static final String ALLOW_SYNC_LOGGER = "ast.log4j2.allow_sync";

  // run this as early as possible to limit the chances of requesting a logger before it runs
  // the configurator requires a Terminator to be injected, which may request a logger and would be requested before an instance of this class is
  // instantiated.
  static {
    init();
  }

  @Inject
  /* default */ Log4j2Configurator() {
    super();
  }

  @Override
  public void configure() {
    // configuration already happened in the static initialization block to make sure it runs as early as possible
    // here just check that the configuration was applied by checking that the logger is an async logger
    Logger logger = Logs.get(getClass());
    Object internalLogger = findActualLogger(logger);
    if (internalLogger instanceof AsyncLogger) {
      return;
    }
    Optional<FirstLogger> firstLogger = Logs.firstLogger();
    Message message = SimpleMessage.of(
        """
        Log4j2 not properly configured: the logger instance type is '{}' rather than '{}'.
        Make sure that {} is loaded as early as possible to properly configure Log4j2 before the first logger is requested.
        {}
        Other logs may have been requested through the SLF4J API with LoggerFactory.getLogger or through the Log4j API with LogManager.getLogger.
        """,
        internalLogger.getClass(),
        AsyncLogger.class,
        getClass(),
        firstLogger.map(value -> SimpleMessage.of("The first logger requested through {} was: {}", Logs.class, value))
            .orElseGet(() -> SimpleMessage.of("No loggers were requested through {}.", Logs.class))
    );
    if (System.getProperty(ALLOW_SYNC_LOGGER) == null) {
      throw new UnsupportedBranchException(message);
    }
    if (logger.isDebugEnabled()) {
      String formattedMessage = message.message();
      logger.debug(formattedMessage);
    }
  }

  @Override
  public void updateLevel(String name, org.slf4j.event.Level level) {
    Configurator.setAllLevels(name, toLog4j2Level(level));
  }

  @Override
  public void updateLevel(Class<?> name, org.slf4j.event.Level level) {
    Configurator.setAllLevels(name.getCanonicalName(), toLog4j2Level(level));
  }

  @Override
  public void updateRootLevel(org.slf4j.event.Level level) {
    Configurator.setRootLevel(toLog4j2Level(level));
  }

  @Override
  public void terminate() {
    LogManager.shutdown();
  }

  @Override
  @Inject
  public void register(@Nonnull Terminator terminator) {
    terminator.register(this, Priority.LOW);
  }

  private Level toLog4j2Level(org.slf4j.event.Level level) {
    return switch (level) {
      case ERROR -> Level.ERROR;
      case WARN -> Level.WARN;
      case INFO -> Level.INFO;
      case DEBUG -> Level.DEBUG;
      case TRACE -> Level.TRACE;
    };
  }

  @SuppressWarnings("PMD.AvoidAccessibilityAlteration")
  private Object findActualLogger(Logger logger) {
    if (logger instanceof Log4jLogger log4jLogger) {
      try {
        // unfortunately, there isn't a great way to do this...
        Field field = Log4jLogger.class.getDeclaredField("logger");
        field.setAccessible(true);
        return field.get(log4jLogger);
      } catch (NoSuchFieldException | IllegalAccessException e) {
        logger.error("Error looking up internal Log4j2 logger by reflection", e);
      }
    }
    return logger;
  }

  @VisibleForTesting
  /* default */ static void init() {
    // do not shut down log4j2 when the JVM shuts down, we will shut it down when it is appropriate to do so, otherwise we may miss some logs
    System.setProperty(ShutdownCallbackRegistry.SHUTDOWN_HOOK_ENABLED, String.valueOf(false));
    // use async loggers
    System.setProperty(Constants.LOG4J_CONTEXT_SELECTOR, AsyncLoggerContextSelector.class.getName());

    // check if the config file to use is explicitly set
    String configFile = System.getProperty(ConfigurationFactory.CONFIGURATION_FILE_PROPERTY);
    if (configFile == null || configFile.isBlank()) {
      // otherwise check if there is a log4j2.yaml in the classpath, if so use it
      if (Resources.find(LOG4J2_YAML_CONFIG).isPresent()) {
        configFile = LOG4J2_YAML_CONFIG;
      } else {
        // otherwise use the default config provided by this module
        configFile = DEFAULT_YAML_CONFIG;
      }
      System.setProperty(ConfigurationFactory.CONFIGURATION_FILE_PROPERTY, configFile);
    }
  }

}
