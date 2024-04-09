package io.lavyzon.commons.db.sql.jdbc;

import java.util.Map;
import javax.annotation.Nonnull;

import io.lavyzon.commons.db.DbConfig;
import io.lavyzon.commons.model.annotation.Model.Property;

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

}
