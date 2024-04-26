package dev.apres.scaffolding.io;

import java.io.ByteArrayOutputStream;

public class FixedSizeByteArrayOutputStream extends ByteArrayOutputStream {

  private final int maxLength;

  public FixedSizeByteArrayOutputStream(int maxLength) {
    super(maxLength);
    this.maxLength = maxLength;
  }

  @Override
  public void write(int b) {
    if (size() < maxLength) {
      super.write(b);
    }
  }

  @Override
  @SuppressWarnings("PMD.AvoidSynchronizedAtMethodLevel")
  public synchronized void write(byte[] buffer, int offset, int length) {
    int remaining = Math.min(length, maxLength - size());
    if (remaining > 0) {
      super.write(buffer, offset, remaining);
    }
  }

}
