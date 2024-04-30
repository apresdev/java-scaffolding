package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.OutputStream;
import javax.annotation.Nonnull;

public class TeeOutputStream extends OutputStream {

  private final OutputStream source;
  private final OutputStream copy;

  public TeeOutputStream(@Nonnull OutputStream source, @Nonnull OutputStream copy) {
    super();
    this.source = source;
    this.copy = copy;
  }

  @Override
  public void write(int b) throws IOException {
    source.write(b);
    copy.write(b);
  }

  @Override
  public void write(@Nonnull byte[] buffer, int offset, int length) throws IOException {
    source.write(buffer, offset, length);
    copy.write(buffer, offset, length);
  }

  @Override
  public void flush() throws IOException {
    source.flush();
    copy.flush();
  }

  @Override
  public void close() throws IOException {
    source.close();
    copy.close();
  }

}
