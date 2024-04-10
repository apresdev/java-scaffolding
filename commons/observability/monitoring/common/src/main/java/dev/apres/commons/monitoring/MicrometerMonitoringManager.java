package dev.apres.scaffolding.monitoring;

import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.Lists;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Metrics;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.composite.CompositeMeterRegistry;

import dev.apres.scaffolding.lifecycle.Terminable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.util.Loop;

@Singleton
/* default */ class MicrometerMonitoringManager extends LogAwareSingleton implements MonitoringManager, Terminable {

  private final CompositeMeterRegistry registry;
  private final List<AutoCloseable> closeables = Lists.newArrayList();

  @Inject
  /* default */ MicrometerMonitoringManager() {
    this(Metrics.globalRegistry);
  }

  /* default */ MicrometerMonitoringManager(CompositeMeterRegistry registry) {
    super();
    this.registry = registry;
  }

  @Override
  @Nonnull
  public MeterRegistry registry() {
    return registry;
  }

  @Override
  @SuppressWarnings({ "PMD.AvoidCatchingGenericException", "PMD.CloseResource" })
  public void terminate() {
    for (AutoCloseable closeable : closeables) {
      try {
        closeable.close();
      } catch (Exception e) {
        log().error("Error closing {}", closeable, e);
      }
    }
    registry.clear();
    registry.close();
  }

  @Override
  @Inject
  public void register(@Nonnull Terminator terminator) {
    terminator.register(this, Priority.LOW);
  }

  @Inject
  /* default */ void init(Set<MetricsBinder> binders, Set<MeterRegistry> registries, MonitoringConfig config) {
    Iterable<Tag> tags = Loop.map(config.tags().entrySet(), tag -> Tag.of(tag.getKey(), tag.getValue()));
    registry.config().commonTags(tags);
    for (MeterRegistry meterRegistry : registries) {
      registry.add(meterRegistry);
    }
    for (MetricsBinder binder : binders) {
      binder.bind(registry, config).forEach(closeables::add);
    }
  }

}
