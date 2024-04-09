package dev.apres.scaffolding.message;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.base.Joiner;
import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.util.Loop;

/**
 * Utility to work with {@link Message}.
 */
public final class Messages {

  private static final String STACK_SEPARATOR = "\n  at ";
  private static final Joiner STACK_JOINER = Joiner.on(STACK_SEPARATOR);

  private Messages() {
    throw new AssertionError();
  }

  /**
   * Formats a message pattern with placeholders with the given parameters.
   *
   * @param pattern the message patterns
   * @param parameters the parameters
   * @return the resolved message
   */
  @Nonnull
  public static String format(@Nonnull String pattern, Object... parameters) {
    return format(pattern, Loop.map(parameters, Messages::nonNull));
  }

  /**
   * Formats a message pattern with placeholders with the given parameters.
   *
   * @param pattern the message patterns
   * @param parameters the parameters
   * @return the resolved message
   */
  @Nonnull
  public static String format(@Nonnull String pattern, @Nonnull List<Object> parameters) {
    Object[] resolved = new Object[parameters.size()];
    for (int i = 0; i < resolved.length; i++) {
      resolved[i] = resolve(parameters.get(i));
    }
    FormattingTuple tuple = MessageFormatter.arrayFormat(pattern, resolved);
    String message = tuple.getMessage();
    Throwable throwable = tuple.getThrowable();
    if (throwable == null) {
      return message;
    }
    return printStackTrace(message, throwable);
  }

  @Nonnull
  public static String printStackTrace(@Nonnull String message, @Nonnull StackTraceElement... stack) {
    StringBuilder sb = new StringBuilder();
    sb.append(message).append(STACK_SEPARATOR);
    STACK_JOINER.appendTo(sb, stack);
    return sb.toString();
  }

  @Nonnull
  public static String printStackTrace(@Nonnull String message, @Nonnull Throwable throwable) {
    return format("{}\n{}", message, printStackTrace(throwable));
  }

  @Nonnull
  public static String printStackTrace(@Nonnull Throwable throwable) {
    return printStackTrace(
        format("{}: {}", throwable.getClass().getName(), throwable.getMessage()),
        throwable.getStackTrace()
    );
  }

  /**
   * Resolves a message parameter.
   *
   * <p>Resolution uses one of the following rules:
   * <ul>
   *   <li>If the message is a {@link Supplier} then {@link Supplier#get()} is invoked</li>
   *   <li>If the message is a {@link Message} then {@link Message#message()} is invoked</li>
   *   <li>If the message is a {@link Optional} then {@link Optional#orElse(Object)} is invoked, using {@code null} as the default value</li>
   * </ul>
   *
   * @param parameter the parameter to resolve
   * @return the resolved parameter
   */
  @Nullable
  /* default */ static Object resolve(@Nullable Object parameter) {
    Object resolved;
    if (parameter instanceof Supplier<?> supplier) {
      resolved = resolve(supplier.get());
    } else if (parameter instanceof Message message) {
      resolved = message.message();
    } else if (parameter instanceof Optional<?> optional) {
      resolved = optional.map(Messages::resolve).orElse(Null.INSTANCE);
    } else {
      resolved = nonNull(parameter);
    }
    return resolved;
  }

  @Nonnull
  /* default */ static Object nonNull(@Nullable Object parameter) {
    return parameter == null ? Null.INSTANCE : parameter;
  }

}
