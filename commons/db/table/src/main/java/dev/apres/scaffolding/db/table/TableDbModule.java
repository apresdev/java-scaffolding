package dev.apres.scaffolding.db.table;

import java.util.Map;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

@Module
public interface TableDbModule {

  @Binds
  TableDbConnectorFactory bindJdbcConnectorFactor(RegistryBasedTableDbConnectorFactory factory);

  @Multibinds
  Map<Class<?>, TableDbConnectorProvider<?>> multiBindTableDbConnectorProvider();

}
