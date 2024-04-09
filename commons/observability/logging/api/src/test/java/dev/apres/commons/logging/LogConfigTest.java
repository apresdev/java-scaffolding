package dev.apres.scaffolding.logging;

import org.slf4j.event.Level;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.test.BaseTest;

class LogConfigTest extends BaseTest implements TestGeneratedModelObject<LogConfig> {

  @Override
  public InstanceWrapper<LogConfig> instances() {
    return new InstanceWrapper<>(
        () -> _LogConfig.builder()
            .root(Level.WARN)
            .julLevel("fine")
            .putLogger("dev.apres.test", Level.INFO)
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
