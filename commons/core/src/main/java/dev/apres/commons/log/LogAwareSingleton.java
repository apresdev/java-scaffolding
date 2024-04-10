package dev.apres.scaffolding.log;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import org.slf4j.Logger;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Abstract class that singletons can extend to easily implement the {@link LogAware} interface.
 *
 * <p>It is important to make sure that only singletons extend this class, otherwise multiple instances of the same logger will be requested, which
 * could have performance impact.
 */
public abstract class LogAwareSingleton implements LogAware {

  private static final Map<Class<?>, StackTraceElement[]> INITIALIZED = Maps.newConcurrentMap();
  private static final AtomicInteger CHECK = new AtomicInteger(0);
  private static final int IGNORE_STACK_ELEMENT = 3;

  @SuppressWarnings("PMD.ProperLogger")
  private final Logger logger;

  protected LogAwareSingleton() {
    super();
    StackTraceElement[] stack = INITIALIZED.putIfAbsent(getClass(), stack());
    if (stack == null || CHECK.get() > 0) {
      this.logger = Logs.get(getClass());
      return;
    }
    throw new UnsupportedBranchException(SimpleMessage.of(
        "Trying to create an instance of {}, which is meant to be a singleton, but another instance has already been created at\n  {}",
        getClass(),
        Joiner.on("\n  ").join(stack)
    ));
  }

  @Override
  public Logger log() {
    return logger;
  }

  public static <T> T build(@Nonnull Supplier<T> builder) {
    try {
      CHECK.incrementAndGet();
      return builder.get();
    } finally {
      CHECK.decrementAndGet();
    }
  }

  private static StackTraceElement[] stack() {
    StackTraceElement[] stack = Thread.currentThread().getStackTrace();
    StackTraceElement[] relevantStack = new StackTraceElement[stack.length - IGNORE_STACK_ELEMENT];
    System.arraycopy(stack, IGNORE_STACK_ELEMENT, relevantStack, 0, relevantStack.length);
    return relevantStack;
  }

}
