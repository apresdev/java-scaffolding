package dev.apres.scaffolding.db.table;

import java.util.UUID;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.test.BaseTest;

class TableDbConnectorTest extends BaseTest {

  @Test
  void testDefaultIdentifier() throws Exception {
    String id = TableDbConnector.defaultIdentifier(new Object());
    Assertions.assertDoesNotThrow(() -> UUID.fromString(id));
  }

  @Test
  void testDefaultIdentifierIdentifiable() throws Exception {
    Object input = new Identifiable<String>() {
      @Nonnull
      @Override
      public String id() {
        return "id1";
      }
    };
    String id = TableDbConnector.defaultIdentifier(input);
    Truth.assertThat(id).isEqualTo("id1");
  }

}
