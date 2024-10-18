package dev.apres.scaffolding.entity;

import javax.annotation.Nonnull;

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
  User,

  /**
   * Reserved for parsing issues.
   */
  Unknown;

  /**
   * Converts an ownership string into an {@link OwnershipType}.
   *
   * <p>Performs a case-insensitive comparison on the {@link OwnershipType#name()}
   *
   * @param name The name to lookup.
   * @return the {@link OwnershipType} or {@link OwnershipType#Unknown} if it cannot be matched.
   */
  public static OwnershipType from(@Nonnull final String name) {
    for (final var ownershipType : OwnershipType.values()) {
      if (ownershipType.name().equalsIgnoreCase(name)) {
        return ownershipType;
      }
    }

    return Unknown;
  }
}
