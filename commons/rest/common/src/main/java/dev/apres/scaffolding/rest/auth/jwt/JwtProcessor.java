package dev.apres.scaffolding.rest.auth.jwt;

import javax.annotation.Nonnull;

import com.auth0.jwt.interfaces.DecodedJWT;

import dev.apres.scaffolding.sort.Sortable;

/**
 * A JWT post processor.
 */
public interface JwtProcessor extends Sortable {

  /**
   * Processes the current user JWT.
   *
   * @param jwt The current user JWT.
   */
  void process(@Nonnull DecodedJWT jwt);

  /**
   * Sets the default order to 0 (don't care).
   */
  @Override
  default int order() {
    return 0;
  }

}
