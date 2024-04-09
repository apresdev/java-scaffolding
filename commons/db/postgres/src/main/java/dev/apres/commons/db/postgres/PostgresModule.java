package dev.apres.scaffolding.db.postgres;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnectorProvider;
import dev.apres.scaffolding.db.sql.jdbc.JdbcModule;

@Module(includes = { JdbcModule.class, _PostgresConfig_Module.class })
public interface PostgresModule {

  @Binds
  @IntoMap
  @ClassKey(PostgresConfig.class)
  JdbcConnectorProvider<?> bindPostgresDbConnectorProvider(PostgresConnectorProvider provider);

}
