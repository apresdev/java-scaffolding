package dev.apres.scaffolding.db.table;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.db.table.filters.rule.TableAccessRule;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterRule;
import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.simple.SimpleRuleEngineProvider;

@Singleton
    /* default */ class RegistryBasedTableDbConnectorFactory implements TableDbConnectorFactory {

  @Nonnull
  private final ClassRegistry<TableDbConnectorProvider<?>> registry = new ConcurrentClassRegistry<>("TableDb providers");

  /**
   * The rule engine used to perform row-level access control.
   */
  @Nonnull
  private final RuleEngine<TableFacts, TableFilterDecision> filterEngine;

  /**
   * The rule engine used to perform entity-level access control.
   */
  @Nonnull
  private final RuleEngine<TableFacts, AccessControlDecision> accessControlEngine;

  @Inject
    /* default */ RegistryBasedTableDbConnectorFactory(
      @Nonnull final Map<Class<?>, TableDbConnectorProvider<?>> providers,
      @Nonnull final Set<TableFilterRule> filterRuleSet,
      @Nonnull final Set<TableAccessRule> accessRuleSet,
      @Nonnull final SimpleRuleEngineProvider ruleEngineProvider
  ) {
    this.registry.registerAll(providers);

    /// Compile the rule engines.
    this.filterEngine = ruleEngineProvider.provide(filterRuleSet);
    this.accessControlEngine = ruleEngineProvider.provide(accessRuleSet);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <C extends TableDbConfig> TableDbConnector connector(final C config) {
    final var provider = (TableDbConnectorProvider<C>) this.registry.find(config.getClass());
    final var delegate = provider.provide(config, this.filterEngine);

    // Wrap the connector in an access-controlled table.
    return new AccessControlledTableConnector(config.name(), delegate, accessControlEngine);
  }

}
