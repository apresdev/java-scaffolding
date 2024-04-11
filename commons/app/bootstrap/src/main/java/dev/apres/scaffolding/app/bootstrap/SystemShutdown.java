package dev.apres.scaffolding.app.bootstrap;

import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;
import javax.inject.Singleton;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.exception.InvalidArgumentException;

@Singleton
/* default */ class SystemShutdown implements Shutdown {

  private static final Logger LOG = LoggerFactory.getLogger(SystemShutdown.class);

  private final Shutdown delegate;
  private final AtomicBoolean down;

  @Inject
  /* default */ SystemShutdown() {
    this(System::exit);
  }

  /* default */ SystemShutdown(Shutdown delegate) {
    super();
    this.delegate = delegate;
    this.down = new AtomicBoolean();
  }

  @Override
  public void shutdown(int status) {
    if (down.compareAndSet(false, true)) {
      delegate.shutdown(status);
    } else {
      LOG.error("JVM should be terminated only once", new InvalidArgumentException("JVM already shutting down"));
    }
  }

}
