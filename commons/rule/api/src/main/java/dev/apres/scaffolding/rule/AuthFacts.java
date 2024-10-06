package dev.apres.scaffolding.rule;

import javax.annotation.Nullable;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.model.annotation.Model;

/**
 * A collection of facts that describe the current user accessing the system.
 */
@Model
public interface AuthFacts extends Facts {

  /**
   * The identifier of the user accessing the system.
   *
   * @return The identifier of the user accessing the system.
   */
  @Nullable
  default String user() {
    return AuthContext.get().user().orElse(null);
  }

  /**
   * The tenant identifier of the user accessing the system.
   *
   * @return The tenant identifier of the user accessing the system.
   */
  @Nullable
  default String tenant() {
    return AuthContext.get().tenant().orElse(null);
  }

  /**
   * The optional group of the user accessing the system.
   *
   * @return The optional group of the user accessing the system.
   */
  @Nullable
  default String group() {
    return AuthContext.get().group().orElse(null);
  }

}
