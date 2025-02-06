package dev.apres.scaffolding.db.sql.hsqldb;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConfig;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;

@Model(typeIdentifier = "hsqldb")
public interface HsqlDbConfig extends JdbcConfig {

  @Nonnull
  @Property(description = "The name of the in-memory database")
  @Override
  String name();

  @Nonnull
  @Override
  @Property(type = PropertyType.COMPUTED)
  default String jdbcUrl() {
    return "jdbc:hsqldb:mem:" + name();
  }

  @Nonnull
  @Override
  default String dependencyCheckSql() {
    return "SELECT 1 FROM INFORMATION_SCHEMA.SYSTEM_USERS";
  }

}
