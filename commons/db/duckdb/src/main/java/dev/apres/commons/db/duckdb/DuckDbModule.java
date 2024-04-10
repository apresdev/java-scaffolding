package dev.apres.scaffolding.db.duckdb;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnectorProvider;
import dev.apres.scaffolding.db.sql.jdbc.JdbcModule;

@Module(includes = { JdbcModule.class, _DuckDbConfig_Module.class })
public interface DuckDbModule {

  @Binds
  @IntoMap
  @ClassKey(DuckDbConfig.class)
  JdbcConnectorProvider<?> bindDuckDbDbConnectorProvider(DuckDbConnectorProvider provider);

}
