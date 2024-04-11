package dev.apres.scaffolding.io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.google.common.base.StandardSystemProperty;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import dev.apres.scaffolding.test.BaseTest;

class TempPathTest extends BaseTest {

  @TempDir
  private Path tempDir;

  @Test
  void testTempPath() throws Exception {
    Path tmpPath;
    try (TempPath tmp = new TempPath()) {
      tmpPath = tmp.path();
      Truth.assertThat(tmp.toString()).isEqualTo(tmpPath.toString());
      Path parent = tmpPath.getParent();
      Truth.assertThat((Object) parent).isEqualTo(Paths.get(StandardSystemProperty.JAVA_IO_TMPDIR.value()));
      tmp.outputStream().write("content");
      Truth.assertThat(Files.exists(tmpPath)).isTrue();
    }
    Truth.assertThat(Files.exists(tmpPath)).isFalse();
  }

  @Test
  void testPathWithPrefixAndSuffix() throws Exception {
    try (TempPath tmp = new TempPath("prefix_", "_suffix")) {
      Truth.assertThat(tmp.toString()).matches(".*/prefix_.*_suffix");
    }
  }

  @Test
  void testPathWithPrefixAndSuffixInDir() throws Exception {
    try (TempPath tmp = new TempPath(tempDir, "prefix_", "_suffix")) {
      Truth.assertThat((Object) tmp.path().getParent()).isEqualTo(tempDir);
      Truth.assertThat(tmp.toString()).matches(".*/prefix_.*_suffix");
    }
  }

  @Test
  void testTempPathDeleteException() throws Exception {
    MockedStatic<Files> files = staticMock(Files.class);
    files.when(() -> Files.exists(any())).thenReturn(true);
    files.when(() -> Files.delete(any())).thenThrow(new IOException("error"));
    TempPath tmp = new TempPath();
    Assertions.assertThrows(UncheckedIOException.class, tmp::close);
  }

  @Test
  void testCreateTempPathException() throws Exception {
    MockedStatic<Files> files = staticMock(Files.class);
    files.when(() -> Files.createTempFile(any(), anyString(), anyString())).thenThrow(new IOException("error"));
    Assertions.assertThrows(UncheckedIOException.class, TempPath::new);
  }

  @Test
  void testCloseNotExist() throws Exception {
    MockedStatic<Files> files = staticMock(Files.class);
    files.when(() -> Files.exists(any())).thenReturn(false);
    Assertions.assertDoesNotThrow(() -> new TempPath().close());
    files.verify(() -> Files.delete(any()), never());
  }

}
