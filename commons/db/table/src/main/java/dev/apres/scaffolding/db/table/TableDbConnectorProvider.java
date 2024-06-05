package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

public interface TableDbConnectorProvider<C extends TableDbConfig> {

  /**
   * Provides the connector using the given config.
   */
  @Nonnull
  TableDbConnector provide(@Nonnull C config);

}
