package dev.apres.scaffolding.db.starrocks;

import java.sql.ResultSet;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;
import dev.apres.scaffolding.db.sql.jdbc.JdbcRecordReader;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;

/* default */ class StarRocksConnector extends JdbcConnector<StarRocksConfig> {

  private final Serde json;

  /* default */ StarRocksConnector(@Nonnull StarRocksConfig config, @Json Serde json) {
    super(config);
    this.json = json;
  }

  @Override
  protected JdbcRecordReader recordReader(Converter converter, ResultSet resultSet) {
    return new StarRocksRecordReader(converter, resultSet, json);
  }

}
