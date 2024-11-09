package dev.apres.scaffolding.model.validation;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.registry.ConcurrentRegistry;
import dev.apres.scaffolding.registry.Registry;
import dev.apres.scaffolding.util.Check;

/**
 * A simple validation provider that registers the DI validators in a registry.  The provider will always provide a non-null validator, using the
 * default {@link Validators#alwaysValid()} if no validator was registered for the given class.
 */
@Singleton
    /* default */ class ValidatorRegistry implements ValidationProvider {

  /**
   * The registry of validators.
   */
  @Nonnull
  private final Registry<Class<?>, Validator<?>> registry;

  /**
   * Creates an instance of a ValidatorRegistry.
   */
  @Inject
  /* default */ ValidatorRegistry(@Nonnull final Map<Class<?>, Validator<?>> validators) {
    Check.notNull(validators, "validators");
    this.registry = new ConcurrentRegistry<>("model.validators");
    this.registry.registerAll(validators);
  }

  @SuppressWarnings("unchecked")
  @Override
  @Nonnull
  public <T> Validator<T> provide(@Nonnull final Class<T> modelClass) {
    Check.notNull(modelClass, "modelClass");
    return (Validator<T>) this.registry.getOrDefault(
        modelClass,
        Validators.alwaysValid()
    );
  }

}
