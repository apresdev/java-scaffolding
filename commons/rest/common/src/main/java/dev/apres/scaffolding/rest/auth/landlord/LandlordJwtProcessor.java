package dev.apres.scaffolding.rest.auth.landlord;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.auth0.jwt.interfaces.DecodedJWT;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.rest.auth.jwt.JwtProcessor;
import dev.apres.scaffolding.util.Check;

@Singleton
    /* default */ class LandlordJwtProcessor extends LogAwareSingleton implements JwtProcessor {

  /**
   * The fixed length of the landlord {@code cognito:group} prefix.
   */
  /* default */ static final int COGNITO_GROUP_PREFIX_LEN = 44;
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Base claims.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  /* default */ static final String CLAIM_COGNITO_GROUPS = "cognito:groups";

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Impersonation claims.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  /* default */ static final String CLAIM_IMPERSONATE_SUB = "custom:impersonate_sub";
  /* default */ static final String CLAIM_IMPERSONATE_TENANT = "custom:impersonate_tenant";
  /* default */ static final String CLAIM_IMPERSONATE_GROUP = "custom:impersonate_group";

  /**
   * Creates an instance of a LandlordJwtProcessor.
   */
  @Inject
  /* default */ LandlordJwtProcessor() {
    super();
  }

  /**
   * Processes the user JWT.
   *
   * <p>The following rules are applied:
   * <ul>
   *   <li>
   *     Group support.
   *    <ul>
   *      <li>Supports group via the "cognito:groups" claim.  Chooses the first group in the list./li>
   *    </ul>
   *   </li>
   * <li>
   *   Impersonation Support
   *   <ul>
   *      <li>Supports user impersonation via the "custom:impersonate_sub" claim.</li>
   *    <li>Supports tenant impersonation via the "custom:impersonate_tenant" claim.</li>
   *    <li>Supports group impersonation via the "custom:impersonate_group" claim./li>
   *   </ul>
   *   </li>
   * </ul>
   *
   * @param jwt The current user JWT.
   */
  @Override
  public void process(@Nonnull final DecodedJWT jwt) {
    Check.notNull(jwt, "jwt");

    processUser(jwt);
    processTenant(jwt);
    processGroup(jwt);
  }

  /**
   * Extracts the user's tenant from the JWT.
   *
   * <p>The following is the logic for the landlord JWT:
   * <ul>
   *   <li>Is {@code custom:impersonate_sub} set? If so, use that.</li>
   *   <li>Otherwise, the {@code sub} claim.</li>
   * </ul>
   *
   * @param jwt The user's auth token.
   */
  private void processUser(@Nonnull final DecodedJWT jwt) {

    final var impersonation = jwt.getClaim(CLAIM_IMPERSONATE_SUB);
    if (!impersonation.isMissing()) {

      log().atDebug()
          .setMessage("impersonating user")
          .addKeyValue("actualUser", AuthContext.get().user().orElse("unknown"))
          .addKeyValue("impersonatedUser", impersonation.asString())
          .log();

      AuthContext.get()
          .impersonate()
          .user(impersonation.asString());
    }

  }

  /**
   * Extracts the user's tenant from the JWT.
   *
   * <p>The following is the logic for the landlord JWT:
   * <ul>
   *   <li>Is {@code custom:impersonate_group} set? If so, extract the tenant ID from that.</li>
   *   <li>Otherwise, use the {@code custom:tenant} claim</li>
   * </ul>
   *
   * @param jwt The user's auth token.
   */
  private void processTenant(@Nonnull final DecodedJWT jwt) {

    final var impersonation = jwt.getClaim(CLAIM_IMPERSONATE_TENANT);
    if (!impersonation.isMissing()) {

      log().atDebug()
          .setMessage("impersonating tenant")
          .addKeyValue("actualTenant", AuthContext.get().tenant().orElse("unknown"))
          .addKeyValue("impersonatedTenant", impersonation.asString())
          .log();

      AuthContext.get()
          .impersonate()
          .tenant(impersonation.asString());

    }

  }

  /**
   * Extracts the user's group from the JWT.
   *
   * <p>The following is the logic for the landlord JWT:
   * <ul>
   *   <li>Is {@code custom:impersonate_group} set? If so, use that role.</li>
   *   <li>Otherwise, use the first role in the {@code cognito:groups} claim.</li>
   * </ul>
   *
   * @param jwt The user's auth token.
   */
  private void processGroup(@Nonnull final DecodedJWT jwt) {

    final var tenant = jwt.getClaim(CLAIM_COGNITO_GROUPS);
    if (!tenant.isMissing()) {
      final var groups = tenant.asList(String.class);

      if (!groups.isEmpty()) {
        AuthContext.get().group(
            decodeCognitoGroup(
                groups.get(0)
            )
        );
      }
    }

    final var impersonation = jwt.getClaim(CLAIM_IMPERSONATE_GROUP);
    if (!impersonation.isMissing()) {

      log().atDebug()
          .setMessage("impersonating group")
          .addKeyValue("actualGroup", AuthContext.get().group().orElse("unknown"))
          .addKeyValue("impersonatedGroup", impersonation.asString())
          .log();

      AuthContext.get()
          .impersonate()
          .group(
              decodeCognitoGroup(
                  impersonation.asString()
              )
          );

    }

  }

  /**
   * Decodes a landlord role claim.
   *
   * <p>The group has a fixed length prefix "tenant-&lt;uuid&gt;-".
   *
   * <p>Example: tenant-e00c298a-db1f-4d8d-8173-e3180a687446-admin
   *
   * @param roleClaim The role claim string.
   * @return The decoded role.
   */
  private String decodeCognitoGroup(@Nonnull final String roleClaim) {
    return roleClaim.substring(COGNITO_GROUP_PREFIX_LEN);
  }

}
