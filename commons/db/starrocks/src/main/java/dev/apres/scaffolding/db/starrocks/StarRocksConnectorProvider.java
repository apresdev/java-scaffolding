package dev.apres.scaffolding.db.starrocks;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.db.sql.jdbc.BaseJdbcConnectorProvider;
import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;

@Singleton
/* default */ class StarRocksConnectorProvider extends BaseJdbcConnectorProvider<StarRocksConfig> {

  private final Serde json;

  @Inject
  /* default */ StarRocksConnectorProvider(@Json Serde json) {
    super();
    this.json = json;
  }

  @Nonnull
  @Override
  protected JdbcConnector<StarRocksConfig> connector(@Nonnull StarRocksConfig config) {
    return new StarRocksConnector(config, json);
  }

}
