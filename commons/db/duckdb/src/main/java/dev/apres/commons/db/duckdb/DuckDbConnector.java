package dev.apres.commons.db.duckdb;

import java.util.TimeZone;
import javax.annotation.Nonnull;

import com.zaxxer.hikari.HikariConfig;

import dev.apres.commons.db.sql.jdbc.JdbcConnector;
import dev.apres.commons.message.Messages;
import dev.apres.commons.unit.ByteUnit;
import dev.apres.commons.unit.UnitQuantity;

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
