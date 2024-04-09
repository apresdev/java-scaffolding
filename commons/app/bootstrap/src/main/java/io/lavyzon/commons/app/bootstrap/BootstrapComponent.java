package io.lavyzon.commons.app.bootstrap;

import java.util.Set;

import io.lavyzon.commons.config.AppConfig;
import io.lavyzon.commons.lifecycle.Initializable;
import io.lavyzon.commons.lifecycle.Terminator;
import io.lavyzon.commons.logging.LogConfigurator;
import io.lavyzon.commons.monitoring.MonitoringManager;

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
