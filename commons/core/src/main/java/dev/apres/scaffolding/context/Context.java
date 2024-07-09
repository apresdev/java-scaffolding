package dev.apres.scaffolding.context;

import javax.annotation.Nonnull;

import org.slf4j.MDC;

import dev.apres.scaffolding.registry.AtomicReferenceSingletonRegistry;
import dev.apres.scaffolding.registry.SingletonRegistry;

/**
 * Utility to share data within a thread.
 *
 * <p>This should be used wisely, it is only meant to replace dependencies between services and avoid passing parameters. It is meant for
 * wide-reaching data that can't reasonably be accessed simply with dependency injection or method parameters. A good example is the authentication
 * context, tracking which user is authenticated.
 *
 * <p>To avoid leaking information, it is important to call {@link Context#reset()} once the data is no longer relevant.
 */
public final class Context {

  private static final SingletonRegistry<ContextData> DEFAULT = new AtomicReferenceSingletonRegistry<>("Default context data");
  private static final ThreadLocal<ContextData> DATA = ThreadLocal.withInitial(() -> DEFAULT.getOrDefault(DefaultContextData::new).restore());

  public static final String INSTANCE_KEY = "instance";
  public static final String VERSION_KEY = "version";

  private Context() {
    throw new AssertionError();
  }

  /**
   * Configures the default context data to use when a new context is created.
   */
  public static void configure(ContextData context) {
    DEFAULT.register(context.copy());
  }

  /**
   * Provides the context data for the current thread.
   */
  @Nonnull
  public static ContextData get() {
    return DATA.get();
  }

  /**
   * Restores the context data to use for the current thread.
   */
  public static void restore(ContextData context) {
    DATA.set(context.restore());
  }

  /**
   * Resets the context data for the current thread.
   */
  public static void reset() {
    DATA.get().clear();
    DATA.remove();
    MDC.clear();
  }

}
