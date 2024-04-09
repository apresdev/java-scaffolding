package dev.apres.scaffolding.logging.log4j2;

import java.util.Optional;

import io.github.classgraph.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.util.Resources;

class Log4j2ConfiguratorMockResourceTest extends BaseLog4j2ConfiguratorTest {

  @BeforeEach
  void beforeEach() throws Exception {
    staticMock(Resources.class).when(() -> Resources.find("log4j2.yaml"))
        .thenReturn(Optional.of(mock(Resource.class)));
    configurator = new Log4j2Configurator();
  }

  @Test
  void testDefaultConfig() throws Exception {
    Log4j2Configurator.init();
    assertSystemProperties("log4j2.yaml");
  }

}
