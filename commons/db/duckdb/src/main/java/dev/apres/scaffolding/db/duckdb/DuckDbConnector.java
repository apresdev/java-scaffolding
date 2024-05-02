package dev.apres.scaffolding.db.duckdb;

import java.util.TimeZone;
import java.util.UUID;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;
import com.zaxxer.hikari.HikariConfig;

import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;
import dev.apres.scaffolding.io.CloseableIterator;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;
import dev.apres.scaffolding.util.Loop;

/* default */ class DuckDbConnector extends JdbcConnector<DuckDbConfig> {

  private static final String READ_ONLY = "duckdb.read_only";
  private static final String MEMORY_LIMIT = "memory_limit";

  /* default */ DuckDbConnector(@Nonnull DuckDbConfig config) {
    super(config);
  }

  @Override
  public void execute(@Nonnull SqlQuery query) {
    super.execute(rewrite(query));
  }

  @Nonnull
  @Override
  public <R> CloseableIterator<R> query(@Nonnull SqlQuery query, @Nonnull SqlRecordBuilder<? extends R> builder) {
    return super.query(rewrite(query), builder);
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

  // todo remove once https://github.com/duckdb/duckdb/issues/10914 is fixed
  private SqlQuery rewrite(SqlQuery query) {
    return new SqlQuery(query.sql(), ImmutableList.copyOf(rewrite(query.parameters())));
  }

  private Iterable<? extends SqlParameter<?>> rewrite(Iterable<SqlParameter<?>> parameters) {
    return Loop.map(parameters, this::rewrite);
  }

  private SqlParameter<?> rewrite(SqlParameter<?> parameter) {
    if (parameter.value() instanceof UUID uuid) {
      return SqlParameter.string(uuid.toString());
    }
    return parameter;
  }

}
