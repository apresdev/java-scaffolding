package dev.apres.scaffolding.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import com.google.common.io.ByteSource;
import com.google.common.reflect.ClassPath.ResourceInfo;
import com.google.common.truth.Truth;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.Resource;
import io.github.classgraph.ScanResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;
import dev.apres.scaffolding.util.Resources;

class IoSuppliersTest extends BaseTest implements TestUtilities {

  private static final String CONTENT = "line1\nline2\nline3\n";
  private static final byte[] BYTES = CONTENT.getBytes(Defaults.DEFAULT_CHARSET);

  private InputStream input;
  private boolean inputClosed;
  private ByteArrayOutputStream output;
  private boolean outputClosed;

  @BeforeEach
  void beforeEach() throws Exception {
    inputClosed = false;
    input = new ByteArrayInputStream(BYTES) {
      @Override
      public void close() throws IOException {
        inputClosed = true;
      }
    };
    outputClosed = false;
    output = new ByteArrayOutputStream() {
      @Override
      public void close() throws IOException {
        outputClosed = true;
      }
    };
  }

  @Test
  void testInputStream() throws Exception {
    InputStreamSupplier supplier = IoSuppliers.from(input);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    assertClose(supplier);
    Truth.assertThat(supplier.toString()).isEqualTo(input.toString());
  }

  @Test
  void testInputStreamSupplier() throws Exception {
    InputStreamSupplier supplier = IoSuppliers.input(() -> input);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    assertClose(supplier);
  }

  @Test
  void testGuavaResourceStream() throws Exception {
    ResourceInfo resource = mock(ResourceInfo.class);
    ByteSource bytes = mock(ByteSource.class);
    when(resource.asByteSource()).thenReturn(bytes);
    when(bytes.openStream()).thenReturn(input);

    String toString = "mocked resource";
    when(resource.toString()).thenReturn(toString);

    InputStreamSupplier supplier = IoSuppliers.from(resource);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    assertClose(supplier);
    Truth.assertThat(supplier.toString()).isEqualTo(toString);

    verify(bytes, times(1)).openStream();
  }

  @Test
  void testClassGraphResourceStream() throws Exception {
    try (ScanResult result = new ClassGraph().scan()) {
      Optional<Resource> resource = Resources.find(result, "test.resource");
      Truth.assertThat(resource).isPresent();
      InputStreamSupplier supplier = IoSuppliers.from(resource.get());
      Truth.assertThat(supplier.readAsString()).isEqualTo("content\n");
    }
  }

  @Test
  void testResourceStreamException() throws Exception {
    ResourceInfo resource = mock(ResourceInfo.class);
    ByteSource bytes = mock(ByteSource.class);
    when(resource.asByteSource()).thenReturn(bytes);
    IOException ex = new IOException("error");
    when(bytes.openStream()).thenThrow(ex);
    when(resource.toString()).thenReturn("resource");

    InputStreamSupplier supplier = IoSuppliers.from(resource);
    IoStreamException streamEx = Assertions.assertThrows(IoStreamException.class, supplier::get);
    Truth.assertThat(streamEx)
        .hasCauseThat()
        .isSameInstanceAs(ex);
    Truth.assertThat(streamEx)
        .hasMessageThat()
        .isEqualTo("Error opening stream for resource");

    supplier.close();
    Truth.assertThat(inputClosed).isFalse();
  }

  @Test
  void testPathInputStream() throws Exception {
    Path path = Paths.get("dir", "file");
    MockedStatic<Files> files = staticMock(Files.class);
    files.when(() -> Files.newInputStream(any(Path.class))).then(invocation -> {
      Path arg = invocation.getArgument(0);
      Truth.assertThat(arg.toString()).isEqualTo(path.toString());
      return input;
    });

    InputStreamSupplier supplier = IoSuppliers.input(path);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    Truth.assertThat(supplier.get()).isSameInstanceAs(input);
    assertClose(supplier);
    Truth.assertThat(supplier.toString()).isEqualTo(path.toString());

    files.verify(() -> Files.newInputStream(any(Path.class)), times(1));
  }

  @Test
  void testPathInputStreamException() throws Exception {
    Path path = Paths.get("dir", "file");
    IOException ex = new IOException("error");
    MockedStatic<Files> files = staticMock(Files.class);
    files.when(() -> Files.newInputStream(any(Path.class))).thenThrow(ex);

    InputStreamSupplier supplier = IoSuppliers.input(path);
    IoStreamException streamEx = Assertions.assertThrows(IoStreamException.class, supplier::get);
    Truth.assertThat(streamEx)
        .hasCauseThat()
        .isSameInstanceAs(ex);
    Truth.assertThat(streamEx)
        .hasMessageThat()
        .isEqualTo("Error opening input stream for dir/file");

    supplier.close();
    Truth.assertThat(inputClosed).isFalse();
  }

  @Test
  void testOutputStream() throws Exception {
    OutputStreamSupplier supplier = IoSuppliers.from(output);
    Truth.assertThat(supplier.get()).isSameInstanceAs(output);
    Truth.assertThat(supplier.get()).isSameInstanceAs(output);
    assertClose(supplier);
    Truth.assertThat(supplier.toString()).isEqualTo(output.toString());
  }

  @Test
  void testOutputStreamSupplier() throws Exception {
    OutputStreamSupplier supplier = IoSuppliers.output(() -> output);
    Truth.assertThat(supplier.get()).isSameInstanceAs(output);
    Truth.assertThat(supplier.get()).isSameInstanceAs(output);
    assertClose(supplier);
  }

  @Test
  void testPathOutputStream() throws Exception {
    Path path = Paths.get("dir", "file");
    MockedStatic<Files> files = staticMock(Files.class);
    files.when(() -> Files.newOutputStream(any(Path.class))).then(invocation -> {
      Path arg = invocation.getArgument(0);
      Truth.assertThat(arg.toString()).isEqualTo(path.toString());
      return output;
    });

    OutputStreamSupplier suppler = IoSuppliers.output(path);
    Truth.assertThat(suppler.get()).isSameInstanceAs(output);
    Truth.assertThat(suppler.get()).isSameInstanceAs(output);
    assertClose(suppler);
    Truth.assertThat(suppler.toString()).isEqualTo(path.toString());

    files.verify(() -> Files.newOutputStream(any(Path.class)), times(1));
  }

  @Test
  void testPathOutputStreamException() throws Exception {
    Path path = Paths.get("dir", "file");
    IOException ex = new IOException("error");
    MockedStatic<Files> files = staticMock(Files.class);
    files.when(() -> Files.newOutputStream(any(Path.class))).thenThrow(ex);

    OutputStreamSupplier supplier = IoSuppliers.output(path);
    IoStreamException streamEx = Assertions.assertThrows(IoStreamException.class, supplier::get);
    Truth.assertThat(streamEx)
        .hasCauseThat()
        .isSameInstanceAs(ex);
    Truth.assertThat(streamEx)
        .hasMessageThat()
        .isEqualTo("Error opening output stream for dir/file");

    supplier.close();
    Truth.assertThat(inputClosed).isFalse();
  }

  @Test
  void testReadBytes() throws Exception {
    Truth.assertThat(IoSuppliers.from(input).readAsBytes()).isEqualTo(BYTES);
    Truth.assertThat(inputClosed).isFalse();
  }

  @Test
  void testReadString() throws Exception {
    Truth.assertThat(IoSuppliers.from(input).readAsString()).isEqualTo(CONTENT);
    Truth.assertThat(inputClosed).isFalse();
  }

  @Test
  void testReadLines() throws Exception {
    assertLines();
  }

  @Test
  void testReadLinesWindowsSeparator() throws Exception {
    input = new ByteArrayInputStream("line1\rline2\rline3".getBytes(Defaults.DEFAULT_CHARSET));
    assertLines();
  }

  @Test
  void testReadLinesMacSeparator() throws Exception {
    input = new ByteArrayInputStream("line1\r\nline2\r\nline3".getBytes(Defaults.DEFAULT_CHARSET));
    assertLines();
  }

  @Test
  void testWriteBytes() throws Exception {
    IoSuppliers.from(output).write(BYTES);
    Truth.assertThat(output.toByteArray()).isEqualTo(BYTES);
    Truth.assertThat(outputClosed).isFalse();
  }

  @Test
  void testWriteString() throws Exception {
    IoSuppliers.from(output).write(CONTENT);
    Truth.assertThat(output.toByteArray()).isEqualTo(BYTES);
    Truth.assertThat(outputClosed).isFalse();
  }

  @Test
  void testWriteLines() throws Exception {
    IoSuppliers.from(output).write(List.of("line1", "line2", "line3"));
    Truth.assertThat(output.toByteArray()).isEqualTo(BYTES);
    Truth.assertThat(outputClosed).isFalse();
  }

  private void assertLines() throws Exception {
    Truth.assertThat(IoSuppliers.from(input).readLines()).containsExactly("line1", "line2", "line3").inOrder();
    Truth.assertThat(inputClosed).isFalse();
  }

  private void assertClose(InputStreamSupplier supplier) {
    Truth.assertThat(inputClosed).isFalse();
    Assertions.assertDoesNotThrow(supplier::close);
    Truth.assertThat(inputClosed).isTrue();
  }

  private void assertClose(OutputStreamSupplier supplier) {
    Truth.assertThat(outputClosed).isFalse();
    Assertions.assertDoesNotThrow(supplier::close);
    Truth.assertThat(outputClosed).isTrue();
  }

}
