package dev.apres.scaffolding.db.starrocks;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnectorProvider;
import dev.apres.scaffolding.db.sql.jdbc.JdbcModule;

@Module(includes = { JdbcModule.class, _StarRocksConfig_Module.class })
public interface StarRocksModule {

  @Binds
  @IntoMap
  @ClassKey(StarRocksConfig.class)
  JdbcConnectorProvider<?> bindStarRocksConnectorProvider(StarRocksConnectorProvider provider);

}
