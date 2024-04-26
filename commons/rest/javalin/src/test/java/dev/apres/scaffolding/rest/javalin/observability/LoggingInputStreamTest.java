package dev.apres.scaffolding.rest.javalin.observability;

import java.io.ByteArrayOutputStream;

import com.google.common.truth.Truth;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.rest.javalin.observability.LoggingServletFilter.LoggingInputStream;
import dev.apres.scaffolding.test.BaseTest;

class LoggingInputStreamTest extends BaseTest {

  @Mock
  private ServletInputStream sis;
  @Mock
  private ReadListener readListener;

  private LoggingInputStream lis;

  @BeforeEach
  void beforeEach() throws Exception {
    lis = new LoggingInputStream(sis, new ByteArrayOutputStream());
  }

  @Test
  void testIsFinished() throws Exception {
    when(sis.isFinished()).thenReturn(true);
    Truth.assertThat(lis.isFinished()).isTrue();
  }

  @Test
  void testIsReady() throws Exception {
    when(sis.isReady()).thenReturn(true);
    Truth.assertThat(lis.isReady()).isTrue();
  }

  @Test
  void testSetReadListener() throws Exception {
    lis.setReadListener(readListener);
    verify(sis).setReadListener(readListener);
  }

  @Test
  void testRead() throws Exception {
    when(sis.read()).thenReturn(1);
    Truth.assertThat(lis.read()).isEqualTo(1);
  }

  @Test
  void testClose() throws Exception {
    lis.close();
    verify(sis).close();
  }

}
