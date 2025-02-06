package dev.apres.scaffolding.db.sql.jdbc;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.db.DbConfig;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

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

  @Nullable
  @Property(description = "The SQL statement to run to init a SQL connection")
  String initSql();

  @Property(description = "The maximum size of the connection pool")
  default int maxPoolSize() {
    return 10;
  }

  @Property(description = "The minimum number of connections to keep idle in the pool")
  default int minIdle() {
    return maxPoolSize();
  }

  @Nonnull
  @Property(description = "The maximum amount of time a connection should be borrowed from the pool")
  default UnitQuantity<DurationUnit> leakThreshold() {
    return new UnitQuantity<>(1, DurationUnit.MINUTE);
  }

  @Nonnull
  default String dependencyCheckSql() {
    return "SELECT 1";
  }

}
