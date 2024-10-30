package dev.apres.scaffolding.entity;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.util.Enums;

/**
 * The types of ownership strategies.
 */
public enum OwnershipType {
  /**
   * Implies a global model.
   *
   * <p>All users can inherently access the model (barring access control rules).
   */
  Global,
  /**
   * Implies a tenant model.
   *
   * <p>Only users in the given tenant can inherently access the model (barring access control rules).
   */
  Tenant,
  /**
   * Implies a user model.
   *
   * <p>Only the user who created the model can inherently access the model (barring access control rules).
   */
  User;

  /**
   * Converts an ownership string into an {@link OwnershipType}.
   *
   * <p>Performs a case-insensitive comparison on the {@link OwnershipType#name()}
   *
   * @param name The name to lookup.
   * @return the {@link OwnershipType}.
   * @throws InvalidArgumentException if the name cannot be matched.
   */
  public static OwnershipType from(@Nonnull final String name) {
    return Enums.fromName(OwnershipType.class, name)
        .orElseThrow(
            () -> new InvalidArgumentException(
                Messages.format("invalid ownership type {}", name)
            )
        );
  }
}
