package dev.apres.scaffolding.blob;

import static org.mockito.Mockito.when;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.TestMockito;

class RegistryBasedBlobStoreConnectorFactoryTest implements TestMockito {

  @Mock
  private BlobStoreConnectorProvider<BlobConfig1> provider1;
  @Mock
  private BlobStoreConnectorProvider<BlobConfig2> provider2;
  @Mock
  private BlobStoreConnector connector1;
  @Mock
  private BlobStoreConnector childConnector1;
  @Mock
  private BlobStoreConnector connector2;

  private BlobStoreConnectorFactory factory;
  private BlobConfig1 config1;
  private BlobConfig2 config2;

  @BeforeEach
  @SuppressWarnings("deprecation")
  void beforeEach() throws Exception {
    factory = new RegistryBasedBlobStoreConnectorFactory(
        Map.of(
            BlobConfig1.class, provider1,
            BlobConfig2.class, provider2
        )
    );

    final BlobConfig1 config1Child = _BlobConfig1.builder()
        .name("test1.1")
        .build();
    config1 = _BlobConfig1.builder()
        .name("test1")
        .putChild("child", config1Child)
        .build();
    config2 = _BlobConfig2.builder()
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
  void testBlobConnector() throws Exception {
    Truth.assertThat(factory.connector(config2)).isSameInstanceAs(connector2);
  }

  @Model
  interface BlobConfig1 extends BlobStoreConfig {}

  @Model
  interface BlobConfig2 extends BlobStoreConfig {}

}
