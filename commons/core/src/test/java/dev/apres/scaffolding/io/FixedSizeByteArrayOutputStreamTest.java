package dev.apres.scaffolding.io;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class FixedSizeByteArrayOutputStreamTest extends BaseTest {

  @Test
  void testWriteLess() throws Exception {
    FixedSizeByteArrayOutputStream os = new FixedSizeByteArrayOutputStream(12);
    os.write(new byte[] { 1, 2, 3 });
    Truth.assertThat(os.toByteArray()).isEqualTo(new byte[] { 1, 2, 3 });
  }

  @Test
  void testWriteExact() throws Exception {
    FixedSizeByteArrayOutputStream os = new FixedSizeByteArrayOutputStream(3);
    os.write(new byte[] { 1, 2, 3 });
    Truth.assertThat(os.toByteArray()).isEqualTo(new byte[] { 1, 2, 3 });
  }

  @Test
  void testWriteMore() throws Exception {
    FixedSizeByteArrayOutputStream os = new FixedSizeByteArrayOutputStream(3);
    os.write(new byte[] { 1, 2, 3, 4, 5 });
    Truth.assertThat(os.toByteArray()).isEqualTo(new byte[] { 1, 2, 3 });
  }

  @Test
  void testWriteMultiple() throws Exception {
    FixedSizeByteArrayOutputStream os = new FixedSizeByteArrayOutputStream(3);
    os.write(new byte[] { 1, 2 });
    os.write(new byte[] { 3, 4 });
    os.write(new byte[] { 5, 6 });
    Truth.assertThat(os.toByteArray()).isEqualTo(new byte[] { 1, 2, 3 });
  }

  @Test
  void testWriteByteByByte() throws Exception {
    FixedSizeByteArrayOutputStream os = new FixedSizeByteArrayOutputStream(3);
    os.write(1);
    os.write(2);
    os.write(3);
    os.write(4);
    os.write(5);
    Truth.assertThat(os.toByteArray()).isEqualTo(new byte[] { 1, 2, 3 });
  }

}
