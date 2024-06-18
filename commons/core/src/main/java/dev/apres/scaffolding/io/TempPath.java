package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.google.common.base.StandardSystemProperty;
import com.google.common.io.MoreFiles;
import com.google.common.io.RecursiveDeleteOption;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.Resource;
import io.github.classgraph.ScanResult;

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

  public InputStreamSupplier inputStream() {
    return IoSuppliers.input(tmp);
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

  public static Path createTmpDir(String prefix) {
    return createTmpDir(Paths.get(StandardSystemProperty.JAVA_IO_TMPDIR.value()), prefix);
  }

  public static Path createTmpDir(Path parent, String prefix) {
    try {
      return Files.createTempDirectory(parent, prefix);
    } catch (IOException e) {
      throw new UncheckedIOException("Error creating tmp directory", e);
    }
  }

  public static void deleteTmpDir(Path dir) {
    try {
      MoreFiles.deleteRecursively(dir, RecursiveDeleteOption.ALLOW_INSECURE);
    } catch (IOException e) {
      throw new UncheckedIOException("Error deleting tmp directory", e);
    }
  }

  @SuppressWarnings("PMD.CloseResource")
  public static void copyResourcesToPath(String resourcePath, Path tmp) {
    try (ScanResult scan = new ClassGraph().acceptPaths(resourcePath).scan()) {
      for (Resource resource : scan.getAllResources()) {
        copyResourceToPath(resource, resourcePath, tmp);
      }
    }
  }

  public static void copyResourceToPath(Resource resource, String prefix, Path tmp) {
    try {
      Path target = tmp.resolve(resource.getPath().substring(prefix.length() + 1));
      Files.createDirectories(target.getParent());
      Files.copy(resource.open(), target);
    } catch (IOException e) {
      throw new UncheckedIOException("Error copying " + resource, e);
    }
  }

}
