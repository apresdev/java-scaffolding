package dev.apres.scaffolding.app.bootstrap;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.LogManager;

import io.micrometer.core.instrument.Gauge;
import org.slf4j.bridge.SLF4JBridgeHandler;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.context.ContextData;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.log.Logs;
import dev.apres.scaffolding.logging.LogConfig;
import dev.apres.scaffolding.logging.LogConfigurator;
import dev.apres.scaffolding.sort.Sortable;
import dev.apres.scaffolding.util.Resources;
import dev.apres.scaffolding.version.Version;

/**
 * Utility to bootstrap an application, given a Dagger dependency graph.
 *
 * @see BootstrapComponent
 * @see BootstrapModule
 */
public final class Bootstrap {

  private static final int BOOTSTRAP_ERROR = -1;
  private static final int COMMAND_ERROR = -2;

  private Bootstrap() {
    throw new AssertionError();
  }

  @SuppressWarnings({ "PMD.GuardLogStatement", "PMD.AvoidCatchingThrowable" })
  public static <C extends BootstrapComponent> C start(Supplier<C> supplier) {
    C component = supplier.get();
    try {
      LogConfigurator logConfigurator = component.logConfigurator();
      logConfigurator.configure();

      Runtime.getRuntime().addShutdownHook(new Thread(component.terminator(), "Terminator"));

      ContextData context = Context.get();
      context.set(Context.INSTANCE_KEY, component.appConfig().identifier()).addToMdc();
      context.set(Context.VERSION_KEY, component.version().toString()).addToMdc();
      Context.configure(context);

      updateLoggers(logConfigurator, component.appConfig().log());

      Version version = Version.loadFor(Bootstrap.class);
      Gauge.builder("ast.info", () -> 1L)
          .description("Apres version info")
          .tag("semver", version.semver())
          .tag("revision", version.revision())
          .tag("build", version.build())
          .tag("time", version.time())
          .register(component.monitoringManager().registry());

      EnvironmentLogger.log(component.appConfig().identifier());

      Sortable.sort(component.initializables()).forEach(Initializable::init);
    } catch (Throwable e) {
      Logs.get(Bootstrap.class).error("Error bootstrapping application", e);
      component.shutdown().shutdown(BOOTSTRAP_ERROR);
    } finally {
      Resources.closeClassPathScanResult();
    }

    return component;
  }

  @SuppressWarnings("PMD.AvoidCatchingThrowable")
  public static <C extends BootstrapComponent> void run(Supplier<? extends C> supplier, Function<? super C, Integer> command) {
    C component = start(supplier);
    int res;
    try {
      res = command.apply(component);
    } catch (Throwable e) {
      Logs.get(Bootstrap.class).error("Error running application", e);
      res = COMMAND_ERROR;
    }
    component.shutdown().shutdown(res);
  }

  private static void updateLoggers(LogConfigurator configurator, LogConfig config) {
    redirectJulToSlf4j(config.julLevel());
    var root = config.root();
    if (root != null) {
      configurator.updateRootLevel(root);
    }
    config.loggers().forEach(configurator::updateLevel);
  }

  // we don't want 3rd party libraries using JUL to write to the console if we don't need
  // this will redirect JUL logs to SLF4J
  private static void redirectJulToSlf4j(String level) {
    SLF4JBridgeHandler.removeHandlersForRootLogger();
    SLF4JBridgeHandler.install();
    LogManager.getLogManager().getLogger("").setLevel(Level.parse(level.toUpperCase(Defaults.DEFAULT_LOCALE)));
  }

}
