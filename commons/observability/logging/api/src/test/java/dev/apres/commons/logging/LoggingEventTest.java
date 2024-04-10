package dev.apres.scaffolding.logging;

import org.slf4j.event.Level;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;
import dev.apres.scaffolding.test.BaseTest;

class LoggingEventTest extends BaseTest implements TestYamlSerializable<LoggingEvent>, TestGeneratedModelObject<LoggingEvent> {

  @Override
  public InstanceWrapper<LoggingEvent> instances() {
    return new InstanceWrapper<>(
        () -> _LoggingEvent.builder()
            .time(MOCK_ZDT)
            .logger("test1")
            .level(Level.ERROR)
            .message("error")
            .thread("main")
            .putContext("c1", "v1")
            .build(),
        _LoggingEvent.builder()
            .time(MOCK_ZDT)
            .logger("test2")
            .level(Level.DEBUG)
            .message("msg")
            .thread("main")
            .thrown("thrown")
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           time: 2009-02-13T23:31:30.123Z
           logger: test1
           level: ERROR
           message: error
           thread: main
           context:
             c1: v1
           """;
  }

}
