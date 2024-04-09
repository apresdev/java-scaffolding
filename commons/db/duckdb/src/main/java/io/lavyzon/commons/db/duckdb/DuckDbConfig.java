package io.lavyzon.commons.db.duckdb;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.db.sql.jdbc.JdbcConfig;
import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;
import io.lavyzon.commons.unit.ByteUnit;
import io.lavyzon.commons.unit.UnitQuantity;

@Model(typeIdentifier = "duckdb")
public interface DuckDbConfig extends JdbcConfig {

  @Nullable
  String path();

  @Nullable
  UnitQuantity<ByteUnit> memoryLimit();

  default boolean readOnly() {
    return false;
  }

  @Nonnull
  @Override
  @Property(type = PropertyType.LAZY)
  default String jdbcUrl() {
    StringBuilder jdbcUrl = new StringBuilder();
    jdbcUrl.append("jdbc:duckdb:");
    String path = path();
    if (path != null) {
      jdbcUrl.append(path);
    }
    return jdbcUrl.toString();
  }

}
