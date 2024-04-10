package dev.apres.scaffolding.io;

import java.util.Iterator;
import java.util.List;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class CloseableIteratorTest extends BaseTest {

  private boolean closed;

  @BeforeEach
  void beforeEach() throws Exception {
    closed = false;
  }

  @Test
  void testIterator() throws Exception {
    List<String> values = Lists.newArrayList();
    try (TestIterator it = new TestIterator()) {
      while (it.hasNext()) {
        values.add(it.next());
      }
    }
    Truth.assertThat(values).containsExactly("a", "b", "c");
    Truth.assertThat(closed).isTrue();
  }

  private class TestIterator implements CloseableIterator<String> {

    private final Iterator<String> delegate = List.of("a", "b", "c").iterator();

    @Override
    public void close() {
      closed = true;
    }

    @Override
    public boolean hasNext() {
      return delegate.hasNext();
    }

    @Override
    public String next() {
      return delegate.next();
    }

  }

}
