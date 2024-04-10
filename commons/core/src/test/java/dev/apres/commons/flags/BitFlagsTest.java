package dev.apres.scaffolding.flags;

import com.google.common.truth.Truth;
import nl.jqno.equalsverifier.Warning;
import nl.jqno.equalsverifier.api.SingleTypeEqualsVerifierApi;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class BitFlagsTest extends BaseTest implements TestModelObject<Flags<Long>> {

  private static final long FLAG1 = 0x1L;
  private static final long FLAG2 = 0x2L;
  private static final long FLAG3 = 0x4L;

  @Override
  public InstanceWrapper<Flags<Long>> instances() {
    return new InstanceWrapper<>(
        () -> BitFlags.init(FLAG1),
        BitFlags.init(FLAG2)
    );
  }

  @Override
  public SingleTypeEqualsVerifierApi<Flags<Long>> equalsVerifier() {
    return TestModelObject.super.equalsVerifier()
        .suppress(Warning.NONFINAL_FIELDS);
  }

  @Test
  void testInitNoFlags() throws Exception {
    Flags<Long> flags = BitFlags.init();
    Truth.assertThat(flags.has(FLAG1)).isFalse();
    Truth.assertThat(flags.has(FLAG2)).isFalse();
    Truth.assertThat(flags.has(FLAG3)).isFalse();
  }

  @Test
  void testOneFlags() throws Exception {
    Flags<Long> flags = BitFlags.init(FLAG1);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isFalse();
    Truth.assertThat(flags.has(FLAG3)).isFalse();
  }

  @Test
  void testAllFlags() throws Exception {
    Flags<Long> flags = BitFlags.init(FLAG1, FLAG2, FLAG3);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isTrue();
    Truth.assertThat(flags.has(FLAG3)).isTrue();
  }

  @Test
  void testAddFlag() throws Exception {
    Flags<Long> flags = BitFlags.init();
    Truth.assertThat(flags.has(FLAG1)).isFalse();
    Truth.assertThat(flags.has(FLAG2)).isFalse();
    Truth.assertThat(flags.has(FLAG3)).isFalse();

    flags = flags.add(FLAG1);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isFalse();
    Truth.assertThat(flags.has(FLAG3)).isFalse();

    flags = flags.add(FLAG2);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isTrue();
    Truth.assertThat(flags.has(FLAG3)).isFalse();

    flags = flags.add(FLAG3);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isTrue();
    Truth.assertThat(flags.has(FLAG3)).isTrue();
  }

  @Test
  void testRemoveFlags() throws Exception {
    Flags<Long> flags = BitFlags.init(FLAG1, FLAG2, FLAG3);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isTrue();
    Truth.assertThat(flags.has(FLAG3)).isTrue();

    flags = flags.remove(FLAG1);
    Truth.assertThat(flags.has(FLAG1)).isFalse();
    Truth.assertThat(flags.has(FLAG2)).isTrue();
    Truth.assertThat(flags.has(FLAG3)).isTrue();

    flags = flags.remove(FLAG2);
    Truth.assertThat(flags.has(FLAG1)).isFalse();
    Truth.assertThat(flags.has(FLAG2)).isFalse();
    Truth.assertThat(flags.has(FLAG3)).isTrue();

    flags = flags.remove(FLAG3);
    Truth.assertThat(flags.has(FLAG1)).isFalse();
    Truth.assertThat(flags.has(FLAG2)).isFalse();
    Truth.assertThat(flags.has(FLAG3)).isFalse();
  }

  @Test
  void testInitTwoFlagsAtOnce() throws Exception {
    Flags<Long> flags = BitFlags.init(3L);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isTrue();
    Truth.assertThat(flags.has(FLAG3)).isFalse();
  }

  @Test
  void testAddTwoFlagsAtOnce() throws Exception {
    Flags<Long> flags = BitFlags.init().add(3L);
    Truth.assertThat(flags.has(FLAG1)).isTrue();
    Truth.assertThat(flags.has(FLAG2)).isTrue();
    Truth.assertThat(flags.has(FLAG3)).isFalse();
  }

  @Test
  void testRemoveTwoFlagsAtOnce() throws Exception {
    Flags<Long> flags = BitFlags.init(7).remove(3L);
    Truth.assertThat(flags.has(FLAG1)).isFalse();
    Truth.assertThat(flags.has(FLAG2)).isFalse();
    Truth.assertThat(flags.has(FLAG3)).isTrue();
  }

}
