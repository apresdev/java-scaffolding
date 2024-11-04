package dev.apres.scaffolding.db.duckdb;

import java.util.TimeZone;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.immutables.value.Value.Check;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConfig;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

@Model(typeIdentifier = "duckdb")
public interface DuckDbConfig extends JdbcConfig {

  @Nullable
  String path();

  @Nullable
  UnitQuantity<ByteUnit> memoryLimit();

  DuckDbConfig withInitSql(String initSql);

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

  @Check
  default DuckDbConfig normalize() {
    String initSql = initSql();
    if (initSql != null && initSql.contains("SET timeZone='")) {
      return this;
    }
    String setTimeZone = Messages.format("SET timeZone='{}'", TimeZone.getDefault().getID());
    return withInitSql(initSql == null ? setTimeZone : Messages.format("{};{}", initSql, setTimeZone));
  }

}
