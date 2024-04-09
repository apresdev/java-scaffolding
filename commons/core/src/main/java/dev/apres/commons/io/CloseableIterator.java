package dev.apres.scaffolding.io;

import java.io.Closeable;
import java.util.Iterator;

/**
 * An iterator over resources fetched from a resource that needs to be closed.
 */
public interface CloseableIterator<T> extends Iterator<T>, Closeable {

  // override without throws IOException
  @Override
  void close();

}
