package dev.apres.scaffolding.db.mysql;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnectorProvider;
import dev.apres.scaffolding.db.sql.jdbc.JdbcModule;

@Module(includes = { JdbcModule.class, _MySqlConfig_Module.class })
public interface MySqlModule {

  @Binds
  @IntoMap
  @ClassKey(MySqlConfig.class)
  JdbcConnectorProvider<?> bindMySqlDbConnectorProvider(MySqlConnectorProvider provider);

}
