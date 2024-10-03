package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TableChangeEventTest {

  @ParameterizedTest
  @EnumSource(TableChangeEvent.Action.class)
  void testAction(@Nonnull final TableChangeEvent.Action action) {
    Truth.assertThat(action).isNotNull();
  }

}
