package dev.apres.scaffolding.type;

import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.UUID;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.test.BaseTest;

class SimpleTypeTest extends BaseTest {

  @Test
  void testCastStringBoolean() throws Exception {
    Truth.assertThat((Boolean) SimpleType.BOOLEAN.cast("true")).isTrue();
  }

  @Test
  void testCastNumberBoolean() throws Exception {
    Truth.assertThat((Boolean) SimpleType.BOOLEAN.cast(0)).isFalse();
    Truth.assertThat((Boolean) SimpleType.BOOLEAN.cast(1)).isTrue();
    Truth.assertThat((Boolean) SimpleType.BOOLEAN.cast(2)).isTrue();
  }

  @Test
  void testCastBadBoolean() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> SimpleType.BOOLEAN.cast(new Object()));
  }

  @Test
  void testCastDateTime() throws Exception {
    Truth.assertThat((ZonedDateTime) SimpleType.DATE_TIME.cast(TestDates.EPOCH_MS)).isEqualTo(TestDates.MOCK_ZDT);
  }

  @Test
  void testCastStringToBinary() throws Exception {
    Truth.assertThat((byte[]) SimpleType.BINARY.cast("abc")).isEqualTo("abc".getBytes(StandardCharsets.UTF_8));
  }

  @Test
  void testCastStringToUuid() throws Exception {
    UUID uuid = UUID.randomUUID();
    String string = uuid.toString();
    Truth.assertThat((UUID) SimpleType.UUID.cast(string)).isEqualTo(uuid);
  }

  @Test
  void testCastUuid() throws Exception {
    UUID uuid = UUID.randomUUID();
    Truth.assertThat((UUID) SimpleType.UUID.cast(uuid)).isEqualTo(uuid);
  }

}
