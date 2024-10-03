package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

/**
 * {@link TableChangeEventParser}s are used to parse change data capture events emitted from table data sources.
 */
public interface TableChangeEventParser {

  /**
   * Parses a table change event payload.
   *
   * @param payload The payload event to be parsed.
   * @return The parsed table change event.
   */
  @Nonnull
  TableChangeEvent parse(@Nonnull String payload);

}
