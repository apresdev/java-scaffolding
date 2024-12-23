package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.test.BaseTest;

class TableChangeEventParserTest extends BaseTest {

  @Mock
  private TableChangeEvent event;

  @Test
  void testParseDefaultOptions() throws Exception {
    Truth.assertThat(new TableChangeEventParser() {

      @Nonnull
      @Override
      public TableChangeEvent parse(@Nonnull String payload, @Nonnull Flags<Options> flags) {
        Truth.assertThat(flags.has(Options.PRESERVE_KEYS)).isFalse();
        return event;
      }
    }.parse("payload")).isSameInstanceAs(event);
  }

}
