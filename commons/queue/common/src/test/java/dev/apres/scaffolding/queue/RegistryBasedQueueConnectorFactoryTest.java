package dev.apres.scaffolding.queue;

import static org.mockito.Mockito.when;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.DependencyRegistry;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.Reflections;
import dev.apres.scaffolding.test.TestMockito;

class RegistryBasedQueueConnectorFactoryTest implements TestMockito {

  @Mock
  private QueueConnectorProvider<QueueConfig1> provider1;
  @Mock
  private QueueConnectorProvider<QueueConfig2> provider2;
  @Mock
  private QueueConnector connector1;
  @Mock
  private QueueConnector childConnector1;
  @Mock
  private QueueConnector connector2;
  @Mock
  private DependencyRegistry dependencyRegistry;

  private QueueConnectorFactory factory;
  private QueueConfig1 config1;
  private QueueConfig2 config2;

  @BeforeEach
  @SuppressWarnings("deprecation")
  void beforeEach() throws Exception {
    factory = new RegistryBasedQueueConnectorFactory(
        Map.of(
            QueueConfig1.class, provider1,
            QueueConfig2.class, provider2
        )
    );
    Reflections.invoke(factory, "configure", new Class<?>[] { DependencyRegistry.class }, new Object[] { dependencyRegistry });

    final QueueConfig1 config1Child = _QueueConfig1.builder()
        .name("test1.1")
        .build();
    config1 = _QueueConfig1.builder()
        .name("test1")
        .putChild("child", config1Child)
        .build();
    config2 = _QueueConfig2.builder()
        .name("test2")
        .build();

    when(provider1.provide(config1)).thenReturn(connector1);
    when(provider1.provide(config1Child)).thenReturn(childConnector1);
    when(provider2.provide(config2)).thenReturn(connector2);
  }

  @Test
  void testConnector() throws Exception {
    Truth.assertThat(factory.connector(config1)).isSameInstanceAs(connector1);
    Truth.assertThat(factory.connector(config2)).isSameInstanceAs(connector2);
  }

  @Test
  void testChildConnector() throws Exception {
    Truth.assertThat(factory.connector(config1, "child")).isSameInstanceAs(childConnector1);
  }

  @Test
  void testMissingChildConnector() throws Exception {
    Truth.assertThat(factory.connector(config1, "missing")).isSameInstanceAs(connector1);
  }

  @Test
  void testQueueConnector() throws Exception {
    Truth.assertThat(factory.connector(config2)).isSameInstanceAs(connector2);
  }

  @Model
  interface QueueConfig1 extends QueueConfig {}

  @Model
  interface QueueConfig2 extends QueueConfig {}

}
