package dev.apres.scaffolding.logging;

import org.slf4j.event.Level;

import dev.apres.scaffolding.lifecycle.Terminable;

/**
 * Configures and manages the logging framework.
 */
public interface LogConfigurator extends Terminable {

  /**
   * Configures the logging framework.
   */
  void configure();

  /**
   * Updates the log level for the given logger name.
   */
  void updateLevel(String name, Level level);

  /**
   * Updates the log level for the logger of the given class.
   */
  void updateLevel(Class<?> name, Level level);

  /**
   * Updates the root logger log level.
   */
  void updateRootLevel(Level level);

}
