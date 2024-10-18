package dev.apres.scaffolding.entity;

import java.util.Objects;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Classes;

/**
 * A utility class for working with entities.
 */
public final class Entities {

  /**
   * Hide the constructor of this utility class.
   */
  private Entities() {
    throw new AssertionError();
  }

  /**
   * Returns true if the class is a global entity.
   *
   * <p>Global entities are annotated as {@code @Entity(ownership= OwnershipType.Global)}.
   *
   * @param clazz The entity class.
   * @param <T> The class type.
   * @return true if the class is an entity, annotated as {@link OwnershipType#Global}.
   * @throws dev.apres.scaffolding.exception.InvalidArgumentException if the supplied class is null or not an entity.
   */
  public static <T> boolean isGlobal(@Nonnull final Class<T> clazz) {
    return hasOwnership(clazz, OwnershipType.Global);
  }

  /**
   * Returns true if the class is a tenant entity.
   *
   * <p>Tenant entities are annotated as {@code @Entity(ownership= OwnershipType.Tenant)}.
   *
   * @param clazz The entity class.
   * @param <T> The class type.
   * @return true if the class is an entity, annotated as {@link OwnershipType#Tenant}.
   * @throws dev.apres.scaffolding.exception.InvalidArgumentException if the supplied class is null or not an entity.
   */
  public static <T> boolean isTenant(@Nonnull final Class<T> clazz) {
    return hasOwnership(clazz, OwnershipType.Tenant);
  }

  /**
   * Returns true if the class is a user entity.
   *
   * <p>User entities are annotated as {@code @Entity(ownership= OwnershipType.User)}.
   *
   * @param clazz The entity class.
   * @param <T> The class type.
   * @return true if the class is an entity, annotated as {@link OwnershipType#User}.
   * @throws dev.apres.scaffolding.exception.InvalidArgumentException if the supplied class is null or not an entity.
   */
  public static <T> boolean isUser(@Nonnull final Class<T> clazz) {
    return hasOwnership(clazz, OwnershipType.User);
  }

  /**
   * Checks if a class is an entity with a given {@link OwnershipType}.
   *
   * @param clazz The entity class.
   * @param <T> The class type.
   * @return true if the class is an entity, annotated as {@link OwnershipType#User}.
   * @throws dev.apres.scaffolding.exception.InvalidArgumentException if the supplied class is null or not an entity.
   */
  private static <T> boolean hasOwnership(@Nonnull final Class<T> clazz, @Nonnull final OwnershipType ownership) {
    return asEntity(clazz).ownership().equals(ownership);
  }

  /**
   * Describes an entity class.
   *
   * @param clazz The entity class.
   * @param <T> The class type.
   * @return the class' {@link Entity} annotation.
   * @throws dev.apres.scaffolding.exception.InvalidArgumentException if the supplied class is null or not an entity.
   */
  @Nonnull
  private static <T> Entity asEntity(@Nonnull final Class<T> clazz) {
    Check.notNull(clazz, "class");

    final var annot = clazz.getAnnotation(Entity.class);
    Check.that(null != annot)
        .otherwise(
            () -> SimpleMessage.of("{} is not an entity", Classes.simpleName(clazz))
        );

    return Objects.requireNonNull(annot);
  }

}
