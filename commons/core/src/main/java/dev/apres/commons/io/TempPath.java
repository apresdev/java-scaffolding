package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.google.common.base.StandardSystemProperty;

import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Wrapper around a temporary path that will be deleted when closed.
 *
 * <p>This allows to create the file in a try-with-resources block and automatically delete the file once done.
 */
public class TempPath implements AutoCloseable {

  private static final Path TMP_DIR = Paths.get(StandardSystemProperty.JAVA_IO_TMPDIR.value());

  private final Path tmp;

  public TempPath() {
    this("", "");
  }

  public TempPath(String prefix, String suffix) {
    this(TMP_DIR, prefix, suffix);
  }

  public TempPath(Path dir, String prefix, String suffix) {
    super();
    try {
      this.tmp = Files.createTempFile(dir, prefix, suffix);
    } catch (IOException e) {
      throw new UncheckedIOException("Error creating tmp file", e);
    }
  }

  public Path path() {
    return tmp;
  }

  public OutputStreamSupplier outputStream() {
    return IoSuppliers.output(tmp);
  }

  @Override
  public void close() {
    if (Files.exists(tmp)) {
      try {
        Files.delete(tmp);
      } catch (IOException e) {
        throw new UncheckedIOException(SimpleMessage.of("Error deleting tmp file {}", tmp).message(), e);
      }
    }
  }

  @Override
  public String toString() {
    return tmp.toString();
  }

}
