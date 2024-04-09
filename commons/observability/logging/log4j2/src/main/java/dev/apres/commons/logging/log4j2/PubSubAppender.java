package dev.apres.scaffolding.logging.log4j2;

import java.io.Serializable;
import java.time.Instant;
import java.time.ZonedDateTime;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.Core;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.spi.StandardLevel;

import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.logging.LoggingEvent;
import dev.apres.scaffolding.logging.LoggingEvents;
import dev.apres.scaffolding.logging._LoggingEvent;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.pubsub.BasePublisher;

@Plugin(
    name = "pubsub",
    category = Core.CATEGORY_NAME,
    elementType = Appender.ELEMENT_TYPE
)
public final class PubSubAppender extends AbstractAppender {

  private static final LogEventPublisher PUBLISHER = new LogEventPublisher();

  static {
    LoggingEvents.PUBLISHER.register(PUBLISHER);
  }

  private PubSubAppender(String name, Filter filter, Layout<? extends Serializable> layout, boolean ignoreExceptions, Property... properties) {
    super(name, filter, layout, ignoreExceptions, properties);
  }

  @Override
  public void append(LogEvent event) {
    PUBLISHER.append(event);
  }

  @PluginBuilderFactory
  public static <B extends PubSubAppenderBuilder<B>> B newBuilder() {
    return new PubSubAppenderBuilder<B>().asBuilder();
  }

  public static class PubSubAppenderBuilder<B extends PubSubAppenderBuilder<B>> extends AbstractAppender.Builder<B>
      implements org.apache.logging.log4j.core.util.Builder<PubSubAppender> {

    @Override
    public PubSubAppender build() {
      return new PubSubAppender(getName(), getFilter(), getLayout(), isIgnoreExceptions(), getPropertyArray());
    }

  }

  private static class LogEventPublisher extends BasePublisher<LoggingEvent> {

    /* default */ void append(LogEvent event) {
      if (hasSubscribers()) {
        notify(toEvent(event));
      }
    }

    private LoggingEvent toEvent(LogEvent event) {
      return _LoggingEvent.builder()
          .time(ZonedDateTime.ofInstant(Instant.ofEpochMilli(event.getTimeMillis()), Dates.DEFAULT_TIME_ZONE))
          .logger(event.getLoggerName())
          .level(toLog4j2Level(event.getLevel()))
          .message(event.getMessage().getFormattedMessage())
          .thread(event.getThreadName())
          .thrown(thrown(event.getThrown()))
          .context(event.getContextData().toMap())
          .build();
    }

    private org.slf4j.event.Level toLog4j2Level(Level level) {
      int intLevel = level.intLevel();
      org.slf4j.event.Level slf4jLevel;
      if (intLevel <= StandardLevel.ERROR.intLevel()) {
        slf4jLevel = org.slf4j.event.Level.ERROR;
      } else if (intLevel <= StandardLevel.WARN.intLevel()) {
        slf4jLevel = org.slf4j.event.Level.WARN;
      } else if (intLevel <= StandardLevel.INFO.intLevel()) {
        slf4jLevel = org.slf4j.event.Level.INFO;
      } else if (intLevel <= StandardLevel.DEBUG.intLevel()) {
        slf4jLevel = org.slf4j.event.Level.DEBUG;
      } else {
        slf4jLevel = org.slf4j.event.Level.TRACE;
      }
      return slf4jLevel;
    }

    private String thrown(Throwable throwable) {
      if (throwable == null) {
        return null;
      }
      return Messages.printStackTrace(throwable);
    }

  }

}
