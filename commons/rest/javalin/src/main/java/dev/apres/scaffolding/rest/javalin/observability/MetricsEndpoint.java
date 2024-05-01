package dev.apres.scaffolding.rest.javalin.observability;

import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.monitoring.MetricExporter;
import dev.apres.scaffolding.registry.ConcurrentRegistry;
import dev.apres.scaffolding.registry.Registry;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest.javalin.JavalinRestException;

@Singleton
/* default */ class MetricsEndpoint {

  private static final String MISSING_METRICS_EXPORTER = "missing_metrics_exporter";

  private final Registry<String, MetricExporter> exporters = new ConcurrentRegistry<>("metric exporters");

  @Inject
  /* default */ MetricsEndpoint(Map<String, MetricExporter> exporters) {
    super();
    this.exporters.registerAll(exporters);
  }

  /* default */ void metrics(Context context) {
    String exporter = context.pathParam("exporter");
    try {
      MetricExporter metricExporter = exporters.get(exporter);
      context.contentType(metricExporter.contentType());
      context.result(metricExporter.metrics());
    } catch (InvalidArgumentException e) {
      throw new JavalinRestException(
          HttpStatus.BAD_REQUEST,
          SimpleMessage.of("Metric exporter '{}' is not registered", exporter),
          _RestError.builder()
              .message(MISSING_METRICS_EXPORTER)
              .description(Messages.format("'{}' is not a valid metric exporter", exporter))
              .build(),
          e
      );
    }
  }

}
