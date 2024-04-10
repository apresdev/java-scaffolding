package dev.apres.scaffolding.app.bootstrap;

/**
 * Denotes a service able to shut down the process.
 */
@FunctionalInterface
public interface Shutdown {

  /**
   * Shuts down the process with the given status code.
   */
  void shutdown(int status);

}
