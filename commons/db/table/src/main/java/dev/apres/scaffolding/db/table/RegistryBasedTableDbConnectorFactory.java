package dev.apres.scaffolding.db.table;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.db.table.filters.rule.TableAccessRule;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessRule;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterRule;
import dev.apres.scaffolding.model.validation.ValidationProvider;
import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;
import dev.apres.scaffolding.registry.ServiceFactory;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.simple.SimpleRuleEngineProvider;

@Singleton
/* default */ class RegistryBasedTableDbConnectorFactory extends ServiceFactory<TableDbConfig, TableDbConnector>
    implements TableDbConnectorFactory {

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
  private final RuleEngine<TableFacts, AccessControlDecision> entityAccessEngine;

  /**
   * The rule engine used to perform entity-level access control.
   */
  @Nonnull
  private final RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine;

  /**
   * The validation provider, used to lookup custom validators for input models.
   */
  @Nonnull
  private final ValidationProvider validationProvider;

  @Inject
  /* default */ RegistryBasedTableDbConnectorFactory(
      @Nonnull final Map<Class<?>, TableDbConnectorProvider<?>> providers,
      @Nonnull final Set<TableFieldAccessRule> fieldAccessRuleSet,
      @Nonnull final Set<TableFilterRule> filterRuleSet,
      @Nonnull final Set<TableAccessRule> accessRuleSet,
      @Nonnull final SimpleRuleEngineProvider ruleEngineProvider,
      @Nonnull final ValidationProvider validationProvider
  ) {
    super("TableDB connector");
    this.registry.registerAll(providers);

    /// Compile the rule engines.
    this.fieldAccessEngine = ruleEngineProvider.provide(fieldAccessRuleSet);
    this.filterEngine = ruleEngineProvider.provide(filterRuleSet);
    this.entityAccessEngine = ruleEngineProvider.provide(accessRuleSet);
    this.validationProvider = validationProvider;
  }

  @SuppressWarnings("unchecked")
  @Override
  public <C extends TableDbConfig> TableDbConnector connector(final C config) {
    return get(config);
  }

  @Nonnull
  @Override
  protected TableDbConnector build(@Nonnull TableDbConfig key) {
    final var provider = (TableDbConnectorProvider<TableDbConfig>) this.registry.find(key);
    final var delegate = provider.provide(key, this.filterEngine, this.fieldAccessEngine);

    // Wrap the final connector in an access-controlled table connector.  This will fire all access control rules BEFORE any validation occurs.  This
    // helps to ensure that the table does not act as an oracle for unauthorized users.
    //
    // Wrap the actual connector in a validated table connector.  This will ensure that only valid models are passed to the concrete table connector.
    return accessControlled(
        key.name(),
        // Wrap the connector in a validated table.
        validated(delegate)
    );
  }

  /**
   * Wraps the delegate in an AccessControlledTableConnector.
   *
   * @param db The name of the table being guarded.
   * @param delegate The delegated TableDbConnector.
   * @return the access controlled table connector.
   */
  private TableDbConnector accessControlled(@Nonnull final String db, @Nonnull final TableDbConnector delegate) {
    return new AccessControlledTableConnector(db, delegate, entityAccessEngine);
  }

  /**
   * Wraps the delegate in an ValidatingTableConnector.
   *
   * @param delegate The delegated TableDbConnector.
   * @return the validated table connector.
   */
  private TableDbConnector validated(@Nonnull final TableDbConnector delegate) {
    return new ValidatingTableConnector(delegate, validationProvider);
  }

}
