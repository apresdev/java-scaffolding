package dev.apres.scaffolding.rest.javalin.observability;

import java.io.ByteArrayOutputStream;

import com.google.common.truth.Truth;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.rest.javalin.observability.LoggingServletFilter.LoggingOutputStream;
import dev.apres.scaffolding.test.BaseTest;

class LoggingOutputStreamTest extends BaseTest {

  @Mock
  private ServletOutputStream sos;
  @Mock
  private WriteListener writeListener;

  private LoggingOutputStream los;

  @BeforeEach
  void beforeEach() throws Exception {
    los = new LoggingOutputStream(sos, new ByteArrayOutputStream());
  }

  @Test
  void testIsReady() throws Exception {
    when(sos.isReady()).thenReturn(true);
    Truth.assertThat(los.isReady()).isTrue();
  }

  @Test
  void testSetWriteListener() throws Exception {
    los.setWriteListener(writeListener);
    verify(sos).setWriteListener(writeListener);
  }

  @Test
  void testWrite() throws Exception {
    los.write(1);
    verify(sos).write(1);
  }

  @Test
  void testClose() throws Exception {
    los.close();
    verify(sos).close();
  }

}
