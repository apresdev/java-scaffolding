# Monitoring

Provides a simple wrapper around [Micrometer](https://micrometer.io/):

* [`MonitoringConfig`](common/src/main/java/dev.apres.scaffolding/monitoring/MonitoringConfig.java) can be added to any `AppConfig` or (by extending
  [`MonitoredAppConfig`](common/src/main/java/dev.apres.scaffolding/monitoring/MonitoredAppConfig.java)) to control JVM, system and log metrics to
  publish.
* Then add [`MonitoringModule`](common/src/main/java/dev.apres.scaffolding/monitoring/MonitoringModule.java) to the Dagger graph to be able to inject
  a [`MonitoringManager`](common/src/main/java/dev.apres.scaffolding/monitoring/MonitoringManager.java), providing access to the Micrometer  
  `MeterRegistry`, which can also be accessed through `Metrics.globalRegistry`.

This set up only allows to collect metrics within the application, it does not publish them anywhere. To do so use one of the configured
implementations:

* `prometheus` will expose an HTTP server for Prometheus to scrape metrics.
  * Add [`PrometheusModule`](prometheus/src/main/java/dev.apres.scaffolding/monitoring/prometheus/PrometheusModule.java) to the Dagger graph
  * Have the `AppConfig` extend
    [`PrometheusMonitoredAppConfig`](prometheus/src/main/java/dev.apres.scaffolding/monitoring/prometheus/PrometheusMonitoredAppConfig.java)
  * Add [`PrometheusServerModule`] to the Dagger graph to start the HTTP server. This is not included by default as the metrics could also be exposed
    through an existing HTTP server (when exposing REST APIs for instance)
* `otlp` will publish metrics using the Open Telemetry Protocol to a collector, or compatible backend. Add
  [`OtlpModule`](otlp/src/main/java/dev.apres.scaffolding/monitoring/otlp/OtlpModule.java) to the Dagger graph, have the `AppConfig` extend
  [`OtlpMonitoredAppConfig`](otlp/src/main/java/dev.apres.scaffolding/monitoring/otlp/OtlpMonitoredAppConfig.java), and define the `monitoring.url`
  property in the configuration file pointing to the backend where metrics should be published.

For example to use Prometheus:

* create an `AppConfig` extending the Prometheus configuration:
  ```java
  import dev.apres.scaffolding.model.annotation.Model;
  import dev.apres.scaffolding.monitoring.prometheus.PrometheusMonitoredAppConfig;
  
  @Model
  public interface MyConfig extends PrometheusMonitoredAppConfig {}
  ```
* create a Dagger graph including the Prometheus module:
  ```java
  import dev.apres.scaffolding.app.bootstrap.App;
  import dev.apres.scaffolding.app.bootstrap.Bootstrap;
  import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
  import dev.apres.scaffolding.monitoring.prometheus.PrometheusModule;
  import dev.apres.scaffolding.monitoring.prometheus.PrometheusModule.PrometheusServerModule;
  
  public final class MyApp {
  
    public static void main(String... args) {
      MyComponent component = Boostrap.start(Dagger_MyComponent_App::create);
      // ...
    }

    @App(
        config = MyConfig.class,
        modules = {
            PrometheusModule.class,
            PrometheusServerModule.class
        }
    )
    interface MyComponent extends BootstrapComponent {}
  }
  ```
