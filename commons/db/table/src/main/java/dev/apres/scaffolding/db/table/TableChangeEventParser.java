package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;

/**
 * {@link TableChangeEventParser}s are used to parse change data capture events emitted from table data sources.
 */
public interface TableChangeEventParser {

  enum Options {
    /**
     * Preserves the collection and entity keys when parsing the payload.
     */
    PRESERVE_KEYS
  }

  /**
   * Parses a table change event payload using the provided flags.
   *
   * @param payload The payload event to be parsed.
   * @param flags The options to apply when parsing the payload.
   * @return The parsed table change event.
   */
  @Nonnull
  TableChangeEvent parse(@Nonnull String payload, @Nonnull Flags<Options> flags);

  /**
   * Parses a table change event payload.
   *
   * @param payload The payload event to be parsed.
   * @return The parsed table change event.
   */
  @Nonnull
  default TableChangeEvent parse(@Nonnull String payload) {
    return parse(payload, EnumFlags.empty());
  }

}
