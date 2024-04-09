package io.lavyzon.commons.db.sql.hsqldb;

import javax.annotation.Nonnull;

import io.lavyzon.commons.db.sql.jdbc.JdbcConfig;
import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;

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

}
