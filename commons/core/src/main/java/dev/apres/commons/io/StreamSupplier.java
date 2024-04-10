package dev.apres.scaffolding.io;

import java.io.Closeable;
import javax.annotation.Nonnull;

/* default */ interface StreamSupplier<S extends Closeable> extends Closeable {

  /**
   * Provides the stream.
   *
   * <p>This doesn't declare that an {@link java.io.IOException} can be thrown, meaning that implementations need to wrap any i/o exception in a
   * runtime exception, or deal with it. Generally opening a stream should work, or at least there are verifications that can be done beforehand to
   * make sure that it will. This avoids having to deal with the checked I/O exception in cases where the stream is not used right away and can't
   * easily be created in a try-with-resource block.
   *
   * <p>Implementations should note that this method is meant to be invoked multiple times and return the same instance of the stream. This is not
   * meant to create a new stream everytime it is invoked.
   *
   * @return the stream
   */
  @Nonnull
  /* default */ S get();

}
