package dev.apres.scaffolding.io;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.concurrent.LazyReference;

/* default */ class StreamWrapper<S extends Closeable> implements StreamSupplier<S> {

  private final Supplier<String> toString;
  private final LazyReference<? extends S> stream;

  /* default */ StreamWrapper(Supplier<String> toString, LazyReference<? extends S> stream) {
    super();
    this.toString = toString;
    this.stream = stream;
  }

  @Override
  @Nonnull
  public S get() {
    return stream.get();
  }

  @Override
  public void close() throws IOException {
    if (stream.computed()) {
      stream.get().close();
    }
  }

  @Override
  public String toString() {
    return toString.get();
  }

  /* default */ static class InputStreamWrapper extends StreamWrapper<InputStream> implements InputStreamSupplier {

    /* default */ InputStreamWrapper(Supplier<String> toString, LazyReference<? extends InputStream> stream) {
      super(toString, stream);
    }

  }

  /* default */ static class OutputStreamWrapper extends StreamWrapper<OutputStream> implements OutputStreamSupplier {

    /* default */ OutputStreamWrapper(Supplier<String> toString, LazyReference<? extends OutputStream> stream) {
      super(toString, stream);
    }

  }

}
