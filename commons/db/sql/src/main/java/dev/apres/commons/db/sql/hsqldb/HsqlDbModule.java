package dev.apres.scaffolding.db.sql.hsqldb;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnectorProvider;
import dev.apres.scaffolding.db.sql.jdbc.JdbcModule;

@Module(includes = { JdbcModule.class, _HsqlDbConfig_Module.class })
public interface HsqlDbModule {

  @Binds
  @IntoMap
  @ClassKey(HsqlDbConfig.class)
  JdbcConnectorProvider<?> bindHsqlDbConnectorProvider(HsqlDbConnectorProvider provider);

}
