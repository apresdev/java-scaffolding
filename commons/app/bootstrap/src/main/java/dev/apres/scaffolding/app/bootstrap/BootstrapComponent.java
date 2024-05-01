package dev.apres.scaffolding.app.bootstrap;

import java.util.Set;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.logging.LogConfigurator;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.version.Version;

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

  Version version();

}
