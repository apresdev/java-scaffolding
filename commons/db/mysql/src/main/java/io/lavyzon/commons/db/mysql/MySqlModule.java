package io.lavyzon.commons.db.mysql;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import io.lavyzon.commons.db.sql.jdbc.JdbcConnectorProvider;
import io.lavyzon.commons.db.sql.jdbc.JdbcModule;

@Module(includes = { JdbcModule.class, _MySqlConfig_Module.class })
public interface MySqlModule {

  @Binds
  @IntoMap
  @ClassKey(MySqlConfig.class)
  JdbcConnectorProvider<?> bindMySqlDbConnectorProvider(MySqlConnectorProvider provider);

}
