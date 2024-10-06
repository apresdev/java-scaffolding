package dev.apres.scaffolding.db.table;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterRule;
import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.simple.SimpleRuleEngineProvider;

@Singleton
    /* default */ class RegistryBasedTableDbConnectorFactory implements TableDbConnectorFactory {

  @Nonnull
  private final ClassRegistry<TableDbConnectorProvider<?>> registry = new ConcurrentClassRegistry<>("TableDb providers");

  @Nonnull
  private final RuleEngine<TableFacts, TableFilterDecision> ruleEngine;

  @Inject
    /* default */ RegistryBasedTableDbConnectorFactory(
      @Nonnull final Map<Class<?>, TableDbConnectorProvider<?>> providers,
      @Nonnull final Set<TableFilterRule> knowledgeBase,
      @Nonnull final SimpleRuleEngineProvider ruleEngineProvider
  ) {
    this.registry.registerAll(providers);

    /// Compile the rule engine.
    this.ruleEngine = ruleEngineProvider.provide(knowledgeBase);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <C extends TableDbConfig> TableDbConnector connector(final C config) {
    final var provider = (TableDbConnectorProvider<C>) this.registry.find(config.getClass());

    return provider.provide(config, this.ruleEngine);
  }

}
