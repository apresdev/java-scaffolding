package dev.apres.scaffolding.db.sql;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConfig;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;

/**
 * Base config for connecting to a SQL database, optionally secured with a username and password.
 */
public interface SqlDbConfig extends JdbcConfig {

  @Nonnull
  @Property(description = "The name of the database protocol to use in the JDBC url (jdbc:<protocol>:)")
  String protocol();

  @Nonnull
  @Property(description = "The host to connect to")
  String host();

  @Nullable
  @Property(description = "The port to connect to, if not the default used by the driver")
  Integer port();

  @Nullable
  @Property(description = "The name of the database to connect to")
  String database();

  @Nullable
  @Property(description = "The username to authenticate with", alias = "user")
  String username();

  @Nullable
  @Property(description = "The password of the user")
  String password();

  @Nonnull
  @Override
  @Property(type = PropertyType.LAZY)
  default String jdbcUrl() {
    StringBuilder jdbcUrl = new StringBuilder();
    jdbcUrl.append("jdbc:").append(protocol()).append("://").append(host());
    Integer port = port();
    if (port != null) {
      jdbcUrl.append(':').append(port);
    }
    String database = database();
    if (database != null) {
      jdbcUrl.append('/').append(database);
    }
    return jdbcUrl.toString();
  }

}
