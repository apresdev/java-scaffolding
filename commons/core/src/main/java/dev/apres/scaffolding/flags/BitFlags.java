package dev.apres.scaffolding.flags;

import java.util.Objects;
import javax.annotation.Nonnull;

public final class BitFlags implements Flags<Long> {

  private long bits;

  private BitFlags(long bits) {
    super();
    this.bits = bits;
  }

  @Override
  public boolean has(@Nonnull Long flag) {
    return (bits & flag) == 0L;
  }

  @Nonnull
  @Override
  public Flags<Long> add(@Nonnull Long flag) {
    bits &= ~flag;
    return this;
  }

  @Nonnull
  @Override
  public Flags<Long> remove(@Nonnull Long flag) {
    bits |= flag;
    return this;
  }

  @Override
  public int hashCode() {
    return Objects.hash(bits);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BitFlags bitFlags = (BitFlags) o;
    return bits == bitFlags.bits;
  }

  public static Flags<Long> init(long... flags) {
    Flags<Long> bits = new BitFlags(Long.MAX_VALUE);
    for (long flag : flags) {
      bits.add(flag);
    }
    return bits;
  }

}
