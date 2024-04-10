package dev.apres.scaffolding.registry;

import javax.annotation.Nonnull;

/**
 * {@link Registry} where the key is a {@link Class} with advanced lookup behaviour based on the class hierarchy. See {@link #find(Class)} for the
 * detailed description of the behaviour.
 *
 * @param <V> the type of values in the registry
 */
public interface ClassRegistry<V> extends WriteOnlyRegistry<Class<?>, V> {

  /**
   * Finds the value in the registry for the type of the object provided, delegating the lookup to {@link #find(Class)}.
   *
   * @param target the type of object to lookup
   * @return the value registered for the type of object requested
   */
  @Nonnull
  V find(@Nonnull Object target);

  /**
   * Finds the value in the registry for the given {@code type}.
   *
   * <p>If there is an exact match in the registry, the value for that type is returned. If there is no exact match, we iterate over all registered
   * values and find the most specific entry that the requested type implements or extends. The most specific means that if:
   * <ul>
   *   <li>{@code A extends B}</li>
   *   <li>{@code B extends C}</li>
   *   <li>{@code D implements A}</li>
   *   <li>and there is an entry in the registry for {@code B} and {@code C}, then a lookup for {@code D} will return B</li>
   * </ul>
   *
   * <p>If a value is found, then it is registered under the requested key so that the next lookup doesn't need to iterate through the entries.
   *
   * <p>If no value can be found, an {@link dev.apres.scaffolding.exception.InvalidArgumentException} is thrown
   *
   * @param type the type to lookup
   * @return the value registered for the type
   */
  @Nonnull
  V find(@Nonnull Class<?> type);

}
