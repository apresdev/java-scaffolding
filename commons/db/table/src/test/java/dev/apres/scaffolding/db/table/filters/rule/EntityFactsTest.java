package dev.apres.scaffolding.db.table.filters.rule;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class EntityFactsTest extends BaseTest {

  @Test
  void testValidateDb() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _EntityFacts.builder()
            .db("")
            .collection(TableKey.parse("tenant:123"))
            .entityName(EntityName.fromClass(EntityFactsTest.class))
            .build()
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("db must not be empty");
  }

}
