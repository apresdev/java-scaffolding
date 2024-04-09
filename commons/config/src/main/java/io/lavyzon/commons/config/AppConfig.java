package io.lavyzon.commons.config;

import java.util.Map;
import javax.annotation.Nonnull;

import io.lavyzon.commons.config.common.EnvConfig;
import io.lavyzon.commons.config.common.SystemConfig;
import io.lavyzon.commons.config.common._EnvConfig;
import io.lavyzon.commons.config.common._SystemConfig;
import io.lavyzon.commons.date.Dates;
import io.lavyzon.commons.logging.LogConfig;
import io.lavyzon.commons.logging._LogConfig;
import io.lavyzon.commons.message.Messages;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;
import io.lavyzon.commons.model.annotation.Model.PropertyUsage;
import io.lavyzon.commons.model.annotation.Model.Transient;

/**
 * Top-level configuration model object for a runnable application, which may contain sub-configuration objects.
 */
public interface AppConfig extends Config {

  @Nonnull
  @Property(usage = PropertyUsage.READ_ONLY, description = "The name of the process this configuration is for")
  String process();

  @Nonnull
  @Property(
      alias = "vars",
      description = "Re-usable variables that can be referenced in other parts of the configuration (in their serialized form"
  )
  Map<String, Object> variables();

  @Nonnull
  @Property(usage = PropertyUsage.READ_ONLY, description = "The name of the server the application is running on")
  default String server() {
    return "${env.HOSTNAME:${env.NAME:${env.COMPUTERNAME:localhost}}}";
  }

  @Nonnull
  @Property(description = "The system properties")
  default SystemConfig system() {
    return _SystemConfig.builder().build();
  }

  @Nonnull
  @Property(description = "Log configuration to override logger levels on startup")
  default LogConfig log() {
    return _LogConfig.builder().build();
  }

  @Nonnull
  @Property(type = PropertyType.COMPUTED, description = "The environment variables")
  @Transient
  default EnvConfig env() {
    return _EnvConfig.builder().build();
  }

  @Nonnull
  @Property(
      type = PropertyType.COMPUTED,
      description = """
                    A unique identifier for the process this configuration is running in.
                    It is a computed value defined in the configuration model just so that it can be referenced by other properties in the\
                    configuration.
                    Assuming that the server and process properties are able to uniquely identify this process, this could be considered a GUID, \
                    where the time when this was computed (on startup) is also appended to the identifier
                    """
  )
  @Transient
  default String identifier() {
    return Messages.format("{}/{}@{}", server(), process(), Dates.INSTANCE.format(Dates.INSTANCE.now()));
  }

}
