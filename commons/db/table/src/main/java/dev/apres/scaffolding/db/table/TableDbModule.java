package dev.apres.scaffolding.db.table;

import java.util.Map;
import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.db.table.filters.rule.TableAccessRule;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterRule;
import dev.apres.scaffolding.model.validation.ValidationModule;
import dev.apres.scaffolding.rule.simple.SimpleRuleModule;

@Module(
    includes = {
        SimpleRuleModule.class,
        ValidationModule.class
    }
)
public interface TableDbModule {

  @Binds
  TableDbConnectorFactory bindRegistryBasedTableDbConnectorFactory(RegistryBasedTableDbConnectorFactory factory);

  @Multibinds
  Map<Class<?>, TableDbConnectorProvider<?>> multiBindTableDbConnectorProvider();

  @Multibinds
  Set<TableFilterRule> multiBindTableFilterRules();

  @Multibinds
  Set<TableAccessRule> multiBindTableAccessRule();

}
