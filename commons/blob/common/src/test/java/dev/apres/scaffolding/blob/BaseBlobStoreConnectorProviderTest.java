package dev.apres.scaffolding.blob;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.test.TestMockito;

class BaseBlobStoreConnectorProviderTest implements TestMockito {

  @Mock
  private BlobStoreConnector connector;
  @Mock
  private BlobStoreConfig config;
  @Mock
  private Terminator terminator;

  @Test
  void testProvide() {

    // Instantiate and configure the provider.
    final BaseBlobStoreConnectorProvider<BlobStoreConfig> provider = new TestConnectorProvider();
    provider.configure(terminator);

    // Invoke the provide method.
    final var output = provider.provide(config);

    // Verify that the value provided came from the abstract method.
    Truth.assertThat(output).isSameInstanceAs(connector);

    // Verify that the terminator was properly registered with the connector.
    verify(connector, times(1)).register(terminator);

  }

  /**
   * A concrete implementation used for testing purposes.
   */
  class TestConnectorProvider extends BaseBlobStoreConnectorProvider<BlobStoreConfig> {

    @Nonnull
    @Override
    protected BlobStoreConnector connector(@Nonnull final BlobStoreConfig config) {
      return connector;
    }

  }

}
