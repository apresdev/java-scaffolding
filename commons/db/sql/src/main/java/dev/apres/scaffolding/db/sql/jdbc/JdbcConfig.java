package dev.apres.scaffolding.db.sql.jdbc;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.DbConfig;
import dev.apres.scaffolding.model.annotation.Model.Property;

/**
 * Base config for a JDBC-backed connector.
 */
public interface JdbcConfig extends DbConfig {

  @Nonnull
  @Property(description = "The JDBC URL to use to connect to the database")
  String jdbcUrl();

  @Nonnull
  @Property(description = "Properties to set for the JDBC connection")
  Map<String, String> properties();

  @Property(description = "The maximum size of the connection pool")
  default int maxPoolSize() {
    return 10;
  }

  @Property(description = "The minimum number of connections to keep idle in the pool")
  default int minIdle() {
    return maxPoolSize();
  }

}
