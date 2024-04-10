package dev.apres.scaffolding.tracing.otel;

import java.util.Set;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.tracing.TracingConfig;
import dev.apres.scaffolding.version.Version;

@Model
public interface OtelTracingConfig extends TracingConfig {

  @Nonnull
  @Property(description = "Tracing baggage keys to copy to the MDC")
  Set<String> baggageToMdc();

  @Property(description = "Trace sampling rate between 0 (no trace collected) and 1 (all traces collected)")
  default double samplingRate() {
    return 1.0;
  }

  @Nonnull
  default OtelConfig otel() {
    return _OtelConfig.builder().build();
  }

  @Model
  interface OtelConfig extends Config {

    @Nonnull
    default String serviceName() {
      return "${process}";
    }

    @Nonnull
    default String serviceVersion() {
      return Messages.format("${system.{}}", Version.SEMVER);
    }

    @Nonnull
    default String scopeName() {
      return "dev.apres.tracing";
    }

    @Nonnull
    default String scopeVersion() {
      return Version.loadFor(getClass()).semver();
    }

  }

}
