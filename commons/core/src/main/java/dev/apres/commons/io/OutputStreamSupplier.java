package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.OutputStream;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Defaults;

/**
 * Supplier for an {@link OutputStream}.
 *
 * <p>The {@link #get()} may be invoked multiple times, the same stream will be provided. This does not create a new stream every time.
 */
public interface OutputStreamSupplier extends StreamSupplier<OutputStream> {

  @Nonnull
  @Override
  OutputStream get();

  /**
   * Writes the provided array of bytes to the stream, without closing the stream.
   *
   * @param bytes the array of bytes
   * @throws IOException if an error occurs writing to the stream
   */
  default void write(@Nonnull byte[] bytes) throws IOException {
    get().write(bytes);
  }

  /**
   * Writes the provided string to the stream, without closing the stream.
   *
   * @param string the string
   * @throws IOException if an error occurs writing to the stream
   */
  default void write(@Nonnull String string) throws IOException {
    write(string.getBytes(Defaults.DEFAULT_CHARSET));
  }

  /**
   * Writes the provided lines to the stream using the system's default line separator, without closing the stream.
   *
   * @param lines the lines to write
   * @throws IOException if an error occurs writing to the stream
   */
  default void write(@Nonnull Iterable<? extends String> lines) throws IOException {
    write(IoSuppliers.LINE_JOINER.join(lines));
    write(IoSuppliers.LINE_SEPARATOR_BYTES);
  }

}
