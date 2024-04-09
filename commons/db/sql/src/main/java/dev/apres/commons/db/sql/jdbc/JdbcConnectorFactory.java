package dev.apres.scaffolding.db.sql.jdbc;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.db.DbConfig;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlDbConnectorFactory;
import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;
import dev.apres.scaffolding.registry.ServiceFactory;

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
