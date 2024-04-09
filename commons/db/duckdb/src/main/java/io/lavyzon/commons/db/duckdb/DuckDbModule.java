package io.lavyzon.commons.db.duckdb;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import io.lavyzon.commons.db.sql.jdbc.JdbcConnectorProvider;
import io.lavyzon.commons.db.sql.jdbc.JdbcModule;

@Module(includes = { JdbcModule.class, _DuckDbConfig_Module.class })
public interface DuckDbModule {

  @Binds
  @IntoMap
  @ClassKey(DuckDbConfig.class)
  JdbcConnectorProvider<?> bindDuckDbDbConnectorProvider(DuckDbConnectorProvider provider);

}
