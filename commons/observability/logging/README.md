# Logging

Abstraction for the configuration of the logging framework.

This simply defines a [`LogConfigurator`](api/src/main/java/dev.apres.scaffolding/logging/LogConfigurator.java) interface to initialize the logging
framework on startup, and update logger level at runtime.

It also provides a [`LoggingEvent`](api/src/main/java/dev.apres.scaffolding/logging/LoggingEvent.java) to model a logging event regardless of the logging
framework used. Provided that implementations register one, then a log event publisher is available under
[`LoggingEvents`](api/src/main/java/dev.apres.scaffolding/logging/LoggingEvents.java) where subscribers can register themselves to be notified of new log
events. See [pub/sub](../../core/README.md#publisher--subscriber).

## Log4j2

The only implementation provided is for [log4j2](https://logging.apache.org/log4j/2.x/).

Include the [`Log4j2Module`](log4j2/src/main/java/dev.apres.scaffolding/logging/log4j2/Log4j2Module.java) in the Dagger graph or manually load
[`Log4j2Configurator`](log4j2/src/main/java/dev.apres.scaffolding/logging/log4j2/Log4j2Configurator.java) to set up log4j2 to:

* use the configuration from
  * the `log4j.configurationFile` system property if set
  * `log4j2.yaml` if available in the classpath
  * `default_log4j2.yaml` provided by this module as a fallback
* configure Log4j2 to use async loggers for better performance
* disable the default shutdown hook to make sure that the log manager is alive during the shutdown process and logs still reach their destination. The
  log manager still needs to be shutdown, which can be done by registering it with the [`Terminator`](../../core/README.md#Terminator) as the last
  priority.

Note that if a logger was requested before loading `Log4j2Configurator`, it will fail. This needs to be done as early as possible in the startup of
the process.

The default log configuration [`default_log4j2.yaml`](log4j2/src/main/resources/default_log4j2.yaml) provides:

* a `console` appender logging events to the console. The level can be controlled with the `log.console.level` system property
* a `json_console` to log events to the console as JSON events, useful for multi-line log events that would otherwise be captured as separate events,
  using the [`log4j2_json_layout.json`](log4j2/src/main/resources/log4j2_json_layout.json) layout
* a "pub-sub" appender registered as the publisher in `LoggingEvents`, for subscribers to register. The log level for this appender is controlled with
  the `log.pubsub.level` system property.

The console appender to use (regular or JSON) is controlled with the `log.appender` system property.

The level for all `dev.apres` loggers is controlled with the `log.level` system property. The level for the root logger is set to `warn`.

## Log Aspect

TODO
