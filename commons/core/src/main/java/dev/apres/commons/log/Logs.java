package dev.apres.scaffolding.log;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nonnull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.message.Messages;

/**
 * Utility to access loggers.
 */
public final class Logs {

  private static final LazyReference<StackTraceElement[]> LAZY_STACK = LazyReference.reference(() -> Thread.currentThread().getStackTrace());
  private static final AtomicReference<FirstLogger> FIRST_LOGGER = new AtomicReference<>();

  private Logs() {
    throw new AssertionError();
  }

  /**
   * Retrieves the logger for the given class.
   *
   * @param type the class to get the logger for
   * @return the logger for the class
   */
  @Nonnull
  public static Logger get(@Nonnull Class<?> type) {
    return get(type.getName());
  }

  /**
   * Retrieves the logger with the given name.
   *
   * @param name the name of the logger
   * @return the logger
   */
  @Nonnull
  public static Logger get(@Nonnull String name) {
    if (!LAZY_STACK.computed()) {
      StackTraceElement[] stack = LAZY_STACK.get();
      // this is not fully thread-safe: if multiple threads request a logger at once on startup, more than one thread may create this first logger
      // with a name that doesn't match the stack (which is fully thread-safe)
      FIRST_LOGGER.set(new FirstLogger(name, stack));
    }
    return LoggerFactory.getLogger(name);
  }

  public static Optional<FirstLogger> firstLogger() {
    return Optional.ofNullable(FIRST_LOGGER.get());
  }

  public record FirstLogger(String name, StackTraceElement[] stack) {

    private static final String LOGS_CLASS_NAME = Logs.class.getName();
    private static final String GET_METHOD_NAME = "get";

    public StackTraceElement[] relevantStack() {
      int start = 0;
      for (StackTraceElement element : stack) {
        start++;
        if (isGetLogStackElement(element)) {
          if (isGetLogStackElement(stack[start])) {
            start++;
          }
          break;
        }
      }
      StackTraceElement[] relevant = new StackTraceElement[stack.length - start];
      System.arraycopy(stack, start, relevant, 0, relevant.length);
      return relevant;
    }

    @Override
    public String toString() {
      return Messages.printStackTrace(
          Messages.format("name: '{}'", name),
          relevantStack()
      );
    }

    private boolean isGetLogStackElement(StackTraceElement element) {
      return LOGS_CLASS_NAME.equals(element.getClassName()) && GET_METHOD_NAME.equals(element.getMethodName());
    }

  }

}
