package io.lavyzon.commons.db.sql.jdbc;

import java.util.Map;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

import io.lavyzon.commons.db.sql.SqlDbConnectorFactory;

@Module
public interface JdbcModule {

  @Binds
  SqlDbConnectorFactory bindJdbcConnectorFactor(JdbcConnectorFactory factory);

  @Multibinds
  Map<Class<?>, JdbcConnectorProvider<?>> multiBindJdbcConnectorProviders();

}
