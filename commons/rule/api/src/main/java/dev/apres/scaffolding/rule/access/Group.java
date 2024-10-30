package dev.apres.scaffolding.rule.access;

import javax.annotation.Nullable;

/**
 * Defines an interface for a model that describes a user's group.
 */
public interface Group {

  /**
   * Returns the user's group.
   *
   * @return The user's group, or null if the user does not belong to a group.
   */
  @Nullable
  String group();

}
