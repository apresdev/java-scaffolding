package dev.apres.commons.app.bootstrap;

import java.util.Set;

import dev.apres.commons.config.AppConfig;
import dev.apres.commons.lifecycle.Initializable;
import dev.apres.commons.lifecycle.Terminator;
import dev.apres.commons.logging.LogConfigurator;
import dev.apres.commons.monitoring.MonitoringManager;

/**
 * Base Dagger component to extend to bootstrap an application with {@link Bootstrap}.
 */
public interface BootstrapComponent {

  LogConfigurator logConfigurator();

  MonitoringManager monitoringManager();

  AppConfig appConfig();

  Set<Initializable> initializables();

  Terminator terminator();

  Shutdown shutdown();

}
