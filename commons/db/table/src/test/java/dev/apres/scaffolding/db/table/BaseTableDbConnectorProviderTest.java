package dev.apres.scaffolding.db.table;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.test.TestMockito;

class BaseTableDbConnectorProviderTest implements TestMockito {

  @Mock
  TableDbConnector connector;
  @Mock
  TableDbConfig config;
  @Mock
  Terminator terminator;

  @Test
  void testProvide() {

    // Instantiate and configure the provider.
    final BaseTableDbConnectorProvider<TableDbConfig> provider = new TestConnectorProvider();
    provider.configure(terminator);

    // Invoke the provide method.
    final var output = provider.provide(config, RuleEngine.empty(), RuleEngine.empty());

    // Verify that the value provided came from the abstract method.
    Truth.assertThat(output).isSameInstanceAs(connector);

    // Verify that the terminator was properly registered with the connector.
    verify(connector, times(1)).register(terminator);

  }

  /**
   * A concrete implementation used for testing purposes.
   */
  class TestConnectorProvider extends BaseTableDbConnectorProvider<TableDbConfig> {

    @Nonnull
    @Override
    protected TableDbConnector connector(
        @Nonnull final TableDbConfig config,
        @Nonnull final RuleEngine<TableFacts, TableFilterDecision> filterEngine,
        @Nonnull final RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine
    ) {
      return connector;
    }

  }

}
