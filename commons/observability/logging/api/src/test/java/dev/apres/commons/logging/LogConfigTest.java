package io.lavyzon.commons.logging;

import org.slf4j.event.Level;

import io.lavyzon.commons.model.annotation.TestGeneratedModelObject;
import io.lavyzon.commons.test.BaseTest;

class LogConfigTest extends BaseTest implements TestGeneratedModelObject<LogConfig> {

  @Override
  public InstanceWrapper<LogConfig> instances() {
    return new InstanceWrapper<>(
        () -> _LogConfig.builder()
            .root(Level.WARN)
            .julLevel("fine")
            .putLogger("io.lavyzon.test", Level.INFO)
            .putLogger("test", Level.INFO)
            .build(),
        _LogConfig.builder().build()
    );
  }

  @Override
  public Flags flags() {
    return TestGeneratedModelObject.super.flags().alwaysValid();
  }

}
