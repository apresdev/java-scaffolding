package dev.apres.scaffolding.monitoring;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

@Model
@JacksonTypeInfo(defaultImplementation = MonitoringConfig.class)
public interface MonitoringConfig extends Config {

  @Nonnull
  @Property(description = "Tags to add to all metrics")
  Map<String, String> tags();

  @Nonnull
  @Property(
      description = """
                    JVM metrics to publish.
                    See https://docs.micrometer.io/micrometer/reference/reference/jvm.html
                    """
  )
  default JvmMonitoringConfig jvm() {
    return _JvmMonitoringConfig.builder().build();
  }

  @Nonnull
  @Property(
      description = """
                    System metrics to publish
                    """
  )
  default SystemMonitoringConfig system() {
    return _SystemMonitoringConfig.builder().build();
  }

  @Property(
      description = """
                    Whether metrics tracking logs emitted are published. Supports log4j2 and logback only.
                    See https://docs.micrometer.io/micrometer/reference/reference/logging.html
                    """
  )
  default boolean log() {
    return true;
  }

  @Model
  interface JvmMonitoringConfig extends Config {

    @Property(
        alias = "cl",
        description = "Whether class loader metrics should be published."
    )
    default boolean classLoader() {
      return true;
    }

    @Property(
        alias = "mem",
        description = "Whether memory metrics should be published."
    )
    default boolean memory() {
      return true;
    }

    @Property(
        alias = "gc",
        description = "Whether garbage collection metrics should be published."
    )
    default boolean garbageCollection() {
      return true;
    }

    @Property(
        alias = "hp",
        description = "Whether heap pressure metrics should be published."
    )
    default boolean heapPressure() {
      return true;
    }

    @Property(
        alias = "compile",
        description = "Whether compile metrics should be published."
    )
    default boolean compilation() {
      return true;
    }

    @Property(description = "Whether thread metrics should be published.")
    default boolean threads() {
      return true;
    }

    @Property(description = "Whether JVM info metrics should be published.")
    default boolean info() {
      return true;
    }

  }

  @Model
  interface SystemMonitoringConfig extends Config {

    @Nonnull
    @Property(
        description = """
                      List of paths for which disk metrics should be published.
                      See https://docs.micrometer.io/micrometer/reference/reference/system.html#system-disk
                      """
    )
    Set<String> disks();

    @Property(
        alias = "cpu",
        description = """
                      Whether CPU usage metrics should be published.
                      See https://docs.micrometer.io/micrometer/reference/reference/system.html#system-processor
                      """
    )
    default boolean processor() {
      return true;
    }

    @Property(
        alias = "fd",
        description = """
                      Whether file descriptors metrics should be published.
                      See https://docs.micrometer.io/micrometer/reference/reference/system.html#system-file
                      """
    )
    default boolean fileDescriptors() {
      return true;
    }

    @Property(
        description = """
                      Whether uptime metrics should be published.
                      See https://docs.micrometer.io/micrometer/reference/reference/system.html#system-uptime
                      """
    )
    default boolean uptime() {
      return true;
    }

  }

}
