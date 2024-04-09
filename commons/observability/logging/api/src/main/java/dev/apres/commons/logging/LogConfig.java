package dev.apres.scaffolding.logging;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.slf4j.event.Level;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;

@Model
public interface LogConfig {

  @Nullable
  Level root();

  @Nonnull
  Map<String, Level> loggers();

  @Nonnull
  @Property(
      description = """
                    The java logging level to enable.
                    This is for JUL only, loggers will still respect the logging framework configuration.
                    However, if this is set to WARN, and a logger is configured to log DEBUG logs,
                    only WARN logs and above emitted by JUL will actually be logged
                    """
  )
  default String julLevel() {
    return java.util.logging.Level.ALL.toString();
  }

}
