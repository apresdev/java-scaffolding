package dev.apres.scaffolding.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class TeeOutputStreamTest extends BaseTest {

  private TeeOutputStream tee;
  private ByteArrayOutputStream output;
  private ByteArrayOutputStream copy;
  private boolean copyFlushed;
  private boolean outFlushed;
  private boolean copyClosed;
  private boolean outClosed;

  @BeforeEach
  void beforeEach() throws Exception {
    copyFlushed = false;
    outFlushed = false;
    copyClosed = false;
    outClosed = false;
    copy = new ByteArrayOutputStream() {
      @Override
      public void flush() throws IOException {
        copyFlushed = true;
      }

      @Override
      public void close() throws IOException {
        copyClosed = true;
      }
    };
    output = new ByteArrayOutputStream() {
      @Override
      public void flush() throws IOException {
        outFlushed = true;
      }

      @Override
      public void close() throws IOException {
        outClosed = true;
      }
    };
    tee = new TeeOutputStream(output, copy);
  }

  @Test
  void testWriteByte() throws Exception {
    tee.write(1);
    Truth.assertThat(output.toByteArray()).isEqualTo(new byte[] { 1 });
    Truth.assertThat(copy.toByteArray()).isEqualTo(new byte[] { 1 });
  }

  @Test
  void testWriteBytes() throws Exception {
    byte[] data = { 1, 2, 3 };
    tee.write(data, 0, 3);
    Truth.assertThat(output.toByteArray()).isEqualTo(data);
    Truth.assertThat(copy.toByteArray()).isEqualTo(data);
  }

  @Test
  void testFlush() throws Exception {
    tee.flush();
    Truth.assertThat(outFlushed).isTrue();
    Truth.assertThat(copyFlushed).isTrue();
  }

  @Test
  void testClose() throws Exception {
    tee.close();
    Truth.assertThat(outClosed).isTrue();
    Truth.assertThat(copyClosed).isTrue();
  }

}
