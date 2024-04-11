package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.InputStream;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;
import com.google.common.io.ByteStreams;

import dev.apres.scaffolding.Defaults;

/**
 * Supplier for an {@link InputStream}.
 *
 * <p>The {@link #get()} may be invoked multiple times, the same stream will be provided. This does not create a new stream every time.
 */
public interface InputStreamSupplier extends StreamSupplier<InputStream> {

  @Nonnull
  @Override
  InputStream get();

  /**
   * Fully reads the content of the stream into an array of bytes, without closing the stream.
   *
   * @throws IOException if an error occurs reading the stream
   */
  @Nonnull
  default byte[] readAsBytes() throws IOException {
    return ByteStreams.toByteArray(get());
  }

  /**
   * Fully reads the content of the stream as a string, without closing the stream.
   *
   * @throws IOException if an error occurs reading the stream
   */
  @Nonnull
  default String readAsString() throws IOException {
    return new String(readAsBytes(), Defaults.DEFAULT_CHARSET);
  }

  /**
   * Fully reads the content of the stream line by line without closing the stream.
   *
   * @throws IOException if an error occurs reading the stream
   */
  @Nonnull
  default Iterable<String> readLines() throws IOException {
    return ImmutableList.copyOf(IoSuppliers.NEW_LINE.split(readAsString()));
  }

}
