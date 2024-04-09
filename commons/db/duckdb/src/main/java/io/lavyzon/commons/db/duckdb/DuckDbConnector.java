package io.lavyzon.commons.db.duckdb;

import java.util.TimeZone;
import javax.annotation.Nonnull;

import com.zaxxer.hikari.HikariConfig;

import io.lavyzon.commons.db.sql.jdbc.JdbcConnector;
import io.lavyzon.commons.message.Messages;
import io.lavyzon.commons.unit.ByteUnit;
import io.lavyzon.commons.unit.UnitQuantity;

/* default */ class DuckDbConnector extends JdbcConnector<DuckDbConfig> {

  private static final String READ_ONLY = "duckdb.read_only";
  private static final String MEMORY_LIMIT = "memory_limit";

  /* default */ DuckDbConnector(@Nonnull DuckDbConfig config) {
    super(config);
  }

  @Override
  protected void configure(@Nonnull HikariConfig hkConfig, @Nonnull DuckDbConfig dbConfig) {
    hkConfig.addDataSourceProperty(READ_ONLY, dbConfig.readOnly());
    hkConfig.setReadOnly(dbConfig.readOnly());
    UnitQuantity<ByteUnit> memoryLimit = dbConfig.memoryLimit();
    if (memoryLimit != null) {
      hkConfig.addDataSourceProperty(MEMORY_LIMIT, memoryLimit.convertTo(ByteUnit.GIBI) + "g");
    }
    hkConfig.setConnectionInitSql(Messages.format("SET timeZone='{}'", TimeZone.getDefault().getID()));
  }

}
