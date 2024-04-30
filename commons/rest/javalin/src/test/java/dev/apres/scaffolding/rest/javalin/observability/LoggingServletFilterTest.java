package dev.apres.scaffolding.rest.javalin.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.rest._RestConfig;
import dev.apres.scaffolding.test.BaseTest;

class LoggingServletFilterTest extends BaseTest {

  @Mock
  private ServletRequest request;
  @Mock
  private ServletResponse response;
  @Mock
  private HttpServletRequest httpRequest;
  @Mock
  private HttpServletResponse httpResponse;
  @Mock
  private FilterChain chain;

  private LoggingServletFilter filter;

  @BeforeEach
  void beforeEach() throws Exception {
    filter = new LoggingServletFilter(_RestConfig.builder().build());
  }

  @Test
  void testDoFilterNonHttp() throws Exception {
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  void testDoFilterNonHttpResponse() throws Exception {
    filter.doFilter(httpRequest, response, chain);
    verify(chain).doFilter(httpRequest, response);
  }

  @Test
  void testDoFilterNonHttpRequest() throws Exception {
    filter.doFilter(request, httpResponse, chain);
    verify(chain).doFilter(request, httpResponse);
  }

}
