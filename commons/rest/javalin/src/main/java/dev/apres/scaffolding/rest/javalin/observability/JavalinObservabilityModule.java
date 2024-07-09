package dev.apres.scaffolding.rest.javalin.observability;

import java.util.EnumSet;
import java.util.function.Consumer;
import javax.inject.Qualifier;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.config.JavalinConfig;
import io.javalin.http.HandlerType;
import io.javalin.micrometer.MicrometerPlugin;
import io.javalin.router.Endpoint;
import jakarta.servlet.DispatcherType;
import org.eclipse.jetty.servlet.FilterHolder;

import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.rest.javalin.OrderedHandler;

@Module
public interface JavalinObservabilityModule {

  String METRICS_ENDPOINT = "/v1/metrics/{exporter}";

  @Provides
  @Singleton
  @IntoSet
  static Consumer<JavalinConfig> provideMicrometerPlugin(MonitoringManager monitoringManager) {
    return cfg -> cfg.registerPlugin(new MicrometerPlugin(micrometerConfig -> micrometerConfig.registry = monitoringManager.registry()));
  }

  @Provides
  @Singleton
  @IntoSet
  static Consumer<JavalinConfig> provideLoggingServletFilter(LoggingServletFilter filter) {
    return cfg -> cfg.pvt.jetty.servletContextHandlerConsumers.add(sch -> sch.addFilter(
        new FilterHolder(filter),
        "/*",
        EnumSet.of(DispatcherType.REQUEST)
    ));
  }

  @Provides
  @Singleton
  @IntoSet
  static Consumer<JavalinConfig> provideRequestLogger(LoggingFilter filter) {
    return cfg -> cfg.pvt.requestLogger = filter;
  }

  @Provides
  @Singleton
  @IntoSet
  static OrderedHandler provideHeaderFilter(HeaderFilter filter) {
    return new OrderedHandler(new Endpoint(HandlerType.AFTER_MATCHED, "/*", filter::handle), OrderedHandler.HEADER_ORDER);
  }

  @Provides
  @Singleton
  @IntoSet
  static OrderedHandler provideTracingFilterBefore(TracingFilter filter) {
    return new OrderedHandler(new Endpoint(HandlerType.BEFORE_MATCHED, "/*", filter::start), OrderedHandler.TRACING_BEFORE_ORDER);
  }

  @Provides
  @Singleton
  @IntoSet
  static OrderedHandler provideTracingFilterAfter(TracingFilter filter) {
    return new OrderedHandler(new Endpoint(HandlerType.AFTER_MATCHED, "/*", filter::stop), OrderedHandler.TRACING_AFTER_ORDER);
  }

  @Provides
  @Singleton
  @IntoSet
  static OrderedHandler provideContextFilter(ContextFilter filter) {
    return new OrderedHandler(new Endpoint(HandlerType.AFTER, "/*", ctx -> filter.reset()), OrderedHandler.CONTEXT_ORDER);
  }

  @Module
  interface JavalinMetricsEndpointModule {

    @Provides
    @IntoSet
    static Endpoint provideMetricsEndpoint(MetricsEndpoint metricsEndpoint) {
      return new Endpoint(HandlerType.GET, METRICS_ENDPOINT, metricsEndpoint::metrics);
    }

    @Provides
    @IntoSet
    @AdminEndpoint
    static String provideMetricsEndpointPath() {
      return METRICS_ENDPOINT.replace("{exporter}", ".*");
    }

  }

  @Qualifier
  @interface AdminEndpoint {}

}
