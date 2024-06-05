package dev.apres.scaffolding.db.table;

import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;

@Singleton
    /* default */ class RegistryBasedTableDbConnectorFactory implements TableDbConnectorFactory {

  private final ClassRegistry<TableDbConnectorProvider<?>> registry = new ConcurrentClassRegistry<>("TableDb providers");

  @Inject
    /* default */ RegistryBasedTableDbConnectorFactory(Map<Class<?>, TableDbConnectorProvider<?>> providers) {
    this.registry.registerAll(providers);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <C extends TableDbConfig> TableDbConnector connector(C config) {
    final TableDbConnectorProvider<C> provider = (TableDbConnectorProvider<C>) this.registry.find(config.getClass());

    return provider.provide(config);
  }

}
