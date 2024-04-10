package dev.apres.scaffolding.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableList;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.apres.scaffolding.test.BaseTest;

class CloseableIteratorWrapperTest extends BaseTest {

  @TempDir
  private Path tmp;

  @Test
  void testIterator() throws Exception {
    AtomicBoolean closed = new AtomicBoolean();
    Stream<String> stream = Stream.of("a", "b", "c").onClose(() -> closed.set(true));
    Iterator<String> iterator = new CloseableIteratorWrapper<>(stream);
    Truth.assertThat(closed.get()).isFalse();
    Truth.assertThat(ImmutableList.copyOf(iterator)).containsExactly("a", "b", "c");
    Truth.assertThat(closed.get()).isTrue();
  }

  @Test
  void testClosedIterator() throws Exception {
    Path file = tmp.resolve("data.txt");
    IoSuppliers.output(file).write(List.of("a", "b", "c"));
    BufferedReader reader = new BufferedReader(new InputStreamReader(IoSuppliers.input(file).get(), StandardCharsets.UTF_8));
    Iterator<String> iterator = new CloseableIteratorWrapper<>(reader.lines().iterator(), () -> {
      try {
        reader.close();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });
    Truth.assertThat(ImmutableList.copyOf(iterator)).containsExactly("a", "b", "c");
    Truth.assertThat(iterator.hasNext()).isFalse();
  }

}
