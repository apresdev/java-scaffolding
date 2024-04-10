package dev.apres.scaffolding.log;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.slf4j.Logger;
import org.slf4j.event.Level;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.UserMessage;

/**
 * Simple wrapper around a logger providing shortcuts to log messages at different log levels.
 *
 * <p>The methods in this interface are generally not meant to be invoked by classes other than implementing classes. However, in rare cases, like
 * aspects, it can allow to identify objects with a logger than can easily be accessed through this interface, instead of using reflection, or using a
 * different logger.
 */
@FunctionalInterface
public interface LogAware {

  /**
   * The logger, which must be provided by each implementing class.
   *
   * @return the logger
   */
  Logger log();

  default void trace(String message, Object... args) {
    log().trace(message, args);
  }

  default void trace(Message message) {
    log(Level.TRACE, message);
  }

  default void debug(String message, Object... args) {
    log().debug(message, args);
  }

  default void debug(Message message) {
    log(Level.DEBUG, message);
  }

  default void info(String message, Object... args) {
    log().info(message, args);
  }

  default void info(Message message) {
    log(Level.INFO, message);
  }

  default void warn(String message, Object... args) {
    log().warn(message, args);
  }

  default void warn(Message message) {
    log(Level.WARN, message);
  }

  default void error(String message, Object... args) {
    log().error(message, args);
  }

  default void error(Message message) {
    log(Level.ERROR, message);
  }

  @SuppressFBWarnings(
      value = "UPM_UNCALLED_PRIVATE_METHOD",
      justification = "False positive: https://github.com/spotbugs/spotbugs/issues/1988"
  )
  private void log(Level level, Message message) {
    if (log().isEnabledForLevel(level)) {
      Message messageToLog;
      if (message instanceof UserMessage userMessage) {
        messageToLog = userMessage.details();
      } else {
        messageToLog = message;
      }
      log().atLevel(level).log(messageToLog.message());
    }
  }

}
