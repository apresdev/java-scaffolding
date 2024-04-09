package dev.apres.scaffolding.io;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

/**
 * Wrapper around an {@link Iterator} that automatically closes resources once there are no more elements.
 */
public class CloseableIteratorWrapper<T> implements CloseableIterator<T> {

  private final Iterator<? extends T> iterator;
  private final Runnable close;
  private final AtomicBoolean closed;

  public CloseableIteratorWrapper(Iterator<? extends T> iterator, Runnable close) {
    super();
    this.iterator = iterator;
    this.close = close;
    this.closed = new AtomicBoolean();
  }

  public CloseableIteratorWrapper(Stream<? extends T> stream) {
    this(stream.iterator(), stream::close);
  }

  @Override
  public void close() {
    try {
      close.run();
    } finally {
      closed.set(true);
    }
  }

  @Override
  public boolean hasNext() {
    if (!closed.get() && iterator.hasNext()) {
      return true;
    }
    close();
    return false;
  }

  @Override
  public T next() {
    return iterator.next();
  }

}
