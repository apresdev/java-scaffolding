package dev.apres.scaffolding.rest.javalin.observability;

import java.io.IOException;
import java.io.OutputStream;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import dev.apres.scaffolding.io.FixedSizeByteArrayOutputStream;
import dev.apres.scaffolding.io.TeeInputStream;
import dev.apres.scaffolding.io.TeeOutputStream;
import dev.apres.scaffolding.rest.RestConfig;

@Singleton
/* default */ class LoggingServletFilter implements Filter {

  private final RestConfig config;

  @Inject
  /* default */ LoggingServletFilter(RestConfig config) {
    super();
    this.config = config;
  }

  @Override
  @SuppressWarnings("PMD.CloseResource")
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    if (request instanceof HttpServletRequest httpServletRequest && response instanceof HttpServletResponse httpServletResponse) {
      FixedSizeByteArrayOutputStream requestBuffer = new FixedSizeByteArrayOutputStream(config.log().maxBodyLength());
      FixedSizeByteArrayOutputStream responseBuffer = new FixedSizeByteArrayOutputStream(config.log().maxBodyLength());
      request.setAttribute(LoggingFilter.REQUEST_BODY_BUFFER, requestBuffer);
      request.setAttribute(LoggingFilter.RESPONSE_BODY_BUFFER, responseBuffer);
      chain.doFilter(
          new LoggingServletRequest(httpServletRequest, requestBuffer),
          new LoggingServletResponse(httpServletResponse, responseBuffer)
      );
    } else {
      chain.doFilter(request, response);
    }
  }

  /* default */ static class LoggingInputStream extends ServletInputStream {

    private final ServletInputStream input;
    private final TeeInputStream tee;

    /* default */ LoggingInputStream(ServletInputStream input, OutputStream buffer) {
      super();
      this.input = input;
      this.tee = new TeeInputStream(input, buffer);
    }

    @Override
    public boolean isFinished() {
      return input.isFinished();
    }

    @Override
    public boolean isReady() {
      return input.isReady();
    }

    @Override
    public void setReadListener(ReadListener readListener) {
      input.setReadListener(readListener);
    }

    @Override
    public int read() throws IOException {
      return tee.read();
    }

    @Override
    public int read(@Nonnull byte[] b, int off, int len) throws IOException {
      return tee.read(b, off, len);
    }

    @Override
    public int available() throws IOException {
      return tee.available();
    }

    @Override
    public void close() throws IOException {
      tee.close();
    }

  }

  /* default */ static class LoggingOutputStream extends ServletOutputStream {

    private final ServletOutputStream output;
    private final TeeOutputStream tee;

    /* default */ LoggingOutputStream(ServletOutputStream output, OutputStream buffer) {
      super();
      this.output = output;
      this.tee = new TeeOutputStream(output, buffer);
    }

    @Override
    public boolean isReady() {
      return output.isReady();
    }

    @Override
    public void setWriteListener(WriteListener writeListener) {
      output.setWriteListener(writeListener);
    }

    @Override
    public void write(int b) throws IOException {
      tee.write(b);
    }

    @Override
    public void write(@Nonnull byte[] b, int off, int len) throws IOException {
      tee.write(b, off, len);
    }

    @Override
    public void close() throws IOException {
      tee.close();
    }

  }

  private static class LoggingServletRequest extends HttpServletRequestWrapper {

    private final OutputStream buffer;

    /* default */ LoggingServletRequest(HttpServletRequest request, OutputStream buffer) {
      super(request);
      this.buffer = buffer;
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
      return new LoggingInputStream(super.getInputStream(), buffer);
    }

  }

  private static class LoggingServletResponse extends HttpServletResponseWrapper {

    private final OutputStream buffer;

    /* default */ LoggingServletResponse(HttpServletResponse response, OutputStream buffer) {
      super(response);
      this.buffer = buffer;
    }

    @Override
    public ServletOutputStream getOutputStream() throws IOException {
      return new LoggingOutputStream(super.getOutputStream(), buffer);
    }

  }

}
