package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.annotation.Nonnull;

public class TeeInputStream extends InputStream {

  private final InputStream input;
  private final OutputStream output;

  public TeeInputStream(@Nonnull InputStream input, @Nonnull OutputStream output) {
    super();
    this.input = input;
    this.output = output;
  }

  @Override
  public int read() throws IOException {
    int b = input.read();
    if (b > 0) {
      output.write(b);
    }
    return b;
  }

  @Override
  public int read(@Nonnull byte[] buffer, int offset, int length) throws IOException {
    int read = input.read(buffer, offset, length);
    if (read >= 0) {
      output.write(buffer, offset, read);
    }
    return read;
  }

  @Override
  public int available() throws IOException {
    return input.available();
  }

  @Override
  public void close() throws IOException {
    input.close();
    output.close();
  }

}
