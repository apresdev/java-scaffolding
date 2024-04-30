package dev.apres.scaffolding.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class TeeInputStreamTest extends BaseTest {

  private static final byte[] DATA = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };

  private TeeInputStream tee;
  private ByteArrayOutputStream copy;
  private boolean inClosed;
  private boolean outClosed;

  @BeforeEach
  void beforeEach() throws Exception {
    inClosed = false;
    outClosed = false;
    copy = new ByteArrayOutputStream() {
      @Override
      public void close() throws IOException {
        outClosed = true;
      }
    };
    tee = new TeeInputStream(new ByteArrayInputStream(DATA) {
      @Override
      public void close() throws IOException {
        inClosed = true;
      }
    }, copy);
  }

  @Test
  void testReadSome() throws Exception {
    Truth.assertThat(tee.read()).isEqualTo(1);
    byte[] bytes = new byte[3];
    Truth.assertThat(tee.read(bytes, 0, 3)).isEqualTo(3);
    Truth.assertThat(bytes).isEqualTo(new byte[] { 2, 3, 4 });
    Truth.assertThat(copy.toByteArray()).isEqualTo(new byte[] { 1, 2, 3, 4 });
  }

  @Test
  void testReadAll() throws Exception {
    byte[] bytes = new byte[10];
    Truth.assertThat(tee.read(bytes, 0, 10)).isEqualTo(9);
    Truth.assertThat(bytes).isEqualTo(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 0 });
    Truth.assertThat(copy.toByteArray()).isEqualTo(DATA);

    Truth.assertThat(tee.read()).isEqualTo(-1);
    Truth.assertThat(copy.toByteArray()).isEqualTo(DATA);
    Truth.assertThat(tee.read(bytes, 0, 10)).isEqualTo(-1);
    Truth.assertThat(copy.toByteArray()).isEqualTo(DATA);
  }

  @Test
  void testAvailable() throws Exception {
    Truth.assertThat(tee.available()).isEqualTo(9);
  }

  @Test
  void testClose() throws Exception {
    tee.close();
    Truth.assertThat(inClosed).isTrue();
    Truth.assertThat(outClosed).isTrue();
  }

}
