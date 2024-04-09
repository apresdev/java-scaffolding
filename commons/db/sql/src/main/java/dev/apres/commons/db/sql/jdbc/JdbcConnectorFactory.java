package dev.apres.commons.db.sql.jdbc;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.commons.db.DbConfig;
import dev.apres.commons.db.sql.SqlDbConnector;
import dev.apres.commons.db.sql.SqlDbConnectorFactory;
import dev.apres.commons.registry.ClassRegistry;
import dev.apres.commons.registry.ConcurrentClassRegistry;
import dev.apres.commons.registry.ServiceFactory;

@Singleton
/* default */ class JdbcConnectorFactory extends ServiceFactory<DbConfig, SqlDbConnector> implements SqlDbConnectorFactory {

  private final ClassRegistry<JdbcConnectorProvider<?>> registry = new ConcurrentClassRegistry<>("JDBC providers");

  @Inject
  /* default */ JdbcConnectorFactory(Map<Class<?>, JdbcConnectorProvider<?>> providers) {
    super("JDBC connector");
    this.registry.registerAll(providers);
  }

  @Override
  public <C extends DbConfig> SqlDbConnector connector(C config) {
    return get(config);
  }

  @SuppressWarnings("deprecation")
  @Nonnull
  @Override
  protected SqlDbConnector build(@Nonnull DbConfig key) {
    return registry.find(key).get(key);
  }

}
