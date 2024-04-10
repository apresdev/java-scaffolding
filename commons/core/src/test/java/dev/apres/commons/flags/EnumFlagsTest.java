package dev.apres.scaffolding.flags;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.flags.EnumFlagsTest.TestFlag;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class EnumFlagsTest extends BaseTest implements TestModelObject<Flags<TestFlag>> {

  enum TestFlag {
    A, B, C
  }

  @Override
  public InstanceWrapper<Flags<TestFlag>> instances() {
    return new InstanceWrapper<>(
        () -> EnumFlags.of(TestFlag.A, TestFlag.C),
        EnumFlags.empty()
    );
  }

  @Test
  void testAddToEmpty() throws Exception {
    Flags<TestFlag> flags = EnumFlags.empty();
    Truth.assertThat(flags.has(TestFlag.A)).isFalse();
    Truth.assertThat(flags.has(TestFlag.B)).isFalse();
    Truth.assertThat(flags.has(TestFlag.C)).isFalse();

    flags = flags.add(TestFlag.A);
    Truth.assertThat(flags.has(TestFlag.A)).isTrue();
    Truth.assertThat(flags.has(TestFlag.B)).isFalse();
    Truth.assertThat(flags.has(TestFlag.C)).isFalse();
  }

  @Test
  void testAddExisting() throws Exception {
    Flags<TestFlag> flags = EnumFlags.of(TestFlag.A);
    Truth.assertThat(flags.has(TestFlag.A)).isTrue();
    Truth.assertThat(flags.has(TestFlag.B)).isFalse();
    Truth.assertThat(flags.has(TestFlag.C)).isFalse();

    flags = flags.add(TestFlag.A);
    Truth.assertThat(flags.has(TestFlag.A)).isTrue();
    Truth.assertThat(flags.has(TestFlag.B)).isFalse();
    Truth.assertThat(flags.has(TestFlag.C)).isFalse();
  }

  @Test
  void testAdd() throws Exception {
    Flags<TestFlag> flags = EnumFlags.of(TestFlag.B, TestFlag.C);
    Truth.assertThat(flags.has(TestFlag.A)).isFalse();
    Truth.assertThat(flags.has(TestFlag.B)).isTrue();
    Truth.assertThat(flags.has(TestFlag.C)).isTrue();

    flags = flags.add(TestFlag.A);
    Truth.assertThat(flags.has(TestFlag.A)).isTrue();
    Truth.assertThat(flags.has(TestFlag.B)).isTrue();
    Truth.assertThat(flags.has(TestFlag.C)).isTrue();
  }

  @Test
  void testRemove() throws Exception {
    Flags<TestFlag> flags = EnumFlags.of(TestFlag.A, TestFlag.B, TestFlag.C);
    Truth.assertThat(flags.has(TestFlag.A)).isTrue();
    Truth.assertThat(flags.has(TestFlag.B)).isTrue();
    Truth.assertThat(flags.has(TestFlag.C)).isTrue();

    flags = flags.remove(TestFlag.A);
    Truth.assertThat(flags.has(TestFlag.A)).isFalse();
    Truth.assertThat(flags.has(TestFlag.B)).isTrue();
    Truth.assertThat(flags.has(TestFlag.C)).isTrue();
  }

  @Test
  void testRemoveMissing() throws Exception {
    Flags<TestFlag> flags = EnumFlags.of(TestFlag.B, TestFlag.C);
    Truth.assertThat(flags.has(TestFlag.A)).isFalse();
    Truth.assertThat(flags.has(TestFlag.B)).isTrue();
    Truth.assertThat(flags.has(TestFlag.C)).isTrue();

    flags = flags.remove(TestFlag.A);
    Truth.assertThat(flags.has(TestFlag.A)).isFalse();
    Truth.assertThat(flags.has(TestFlag.B)).isTrue();
    Truth.assertThat(flags.has(TestFlag.C)).isTrue();
  }

}
