package dev.apres.scaffolding.rest.auth.landlord;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Singleton;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.collect.Iterables;
import com.google.common.truth.Truth;
import dagger.Component;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rest.auth.jwt.JwtProcessor;
import dev.apres.scaffolding.test.BaseTest;

class LandlordJwtProcessorTest extends BaseTest {

  private static final String USER_ID = "c1ab9590-0061-705c-03f0-536ebfccdb9f";
  private static final String TENANT_ID = "e00c298a-db1f-4d8d-8173-e3180a687446";

  private static JwtProcessor harness;

  @BeforeEach
  void setupTest() {
    AuthContext.get().clear();
  }

  @Test
  void testNullJwt() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> harness.process(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("jwt must not be null");
  }

  @Test
  void testEmptyJwt() {
    final var jwt = JWT.create()
        .sign(Algorithm.HMAC256("secret"));

    final var input = JWT.decode(jwt);

    harness.process(input);

    Truth.assertThat(currentUser()).isEmpty();
    Truth.assertThat(currentTenant()).isEmpty();
    Truth.assertThat(currentGroup()).isEmpty();
  }

  @BeforeAll
  static void setupSuite() {
    final var component = DaggerLandlordJwtProcessorTest_TestComponent.create();
    final var processors = component.jwtProcessors();
    Truth.assertThat(processors).hasSize(1);
    harness = Iterables.getFirst(processors, null);
    Truth.assertThat(harness).isNotNull();
  }

  @Nullable
  static Optional<String> currentUser() {
    return AuthContext.get().user();
  }

  @Nullable
  static Optional<String> currentTenant() {
    return AuthContext.get().tenant();
  }

  @Nullable
  static Optional<String> currentGroup() {
    return AuthContext.get().group();
  }

  @Nullable
  static Optional<String> impersonatedByUser() {
    return AuthContext.get().impersonatedBy().user();
  }

  @Nullable
  static Optional<String> impersonatedByTenant() {
    return AuthContext.get().impersonatedBy().tenant();
  }

  @Nullable
  static Optional<String> impersonatedByGroup() {
    return AuthContext.get().impersonatedBy().group();
  }

  /**
   * A test component used to test the dependency injection of the {@link LandlordJwtProcessor}.
   */
  @Singleton
  @Component(
      modules = {
          LandlordModule.class
      }
  )
  interface TestComponent {

    /**
     * The collection of JWT processors.
     *
     * <p>This tests that the {@link LandlordJwtProcessor} is properly registered in the {@link dev.apres.scaffolding.rest.auth.jwt.JwtModule}
     *
     * @return The collection of JWT processors.
     */
    Set<JwtProcessor> jwtProcessors();

  }

  @Nested
  class User {

    @Test
    void testDecodeImpersonatedUser() {
      final var impersonated = "3160d489-0a14-4f8d-95f4-be175ecafd79";

      AuthContext.get().user(USER_ID);

      final var jwt = JWT.create()
          .withClaim(LandlordJwtProcessor.CLAIM_IMPERSONATE_SUB, impersonated)
          .sign(Algorithm.HMAC256("secret"));

      final var input = JWT.decode(jwt);

      harness.process(input);

      Truth.assertThat(currentUser()).hasValue(impersonated);
      Truth.assertThat(currentTenant()).isEmpty();
      Truth.assertThat(currentGroup()).isEmpty();

      Truth.assertThat(impersonatedByUser()).hasValue(USER_ID);
      Truth.assertThat(impersonatedByTenant()).isEmpty();
      Truth.assertThat(impersonatedByGroup()).isEmpty();
    }

  }

  @Nested
  class Tenant {

    @Test
    void testDecodeImpersonatedTenant() {
      final var impersonated = "8d41962e-f3f7-4480-a8d2-92282c748d48";

      AuthContext.get().tenant(TENANT_ID);

      final var jwt = JWT.create()
          .withClaim(LandlordJwtProcessor.CLAIM_IMPERSONATE_TENANT, impersonated)
          .sign(Algorithm.HMAC256("secret"));

      final var input = JWT.decode(jwt);

      harness.process(input);

      Truth.assertThat(currentUser()).isEmpty();
      Truth.assertThat(currentTenant()).hasValue(impersonated);
      Truth.assertThat(currentGroup()).isEmpty();

      Truth.assertThat(impersonatedByUser()).isEmpty();
      Truth.assertThat(impersonatedByTenant()).hasValue(TENANT_ID);
      Truth.assertThat(impersonatedByGroup()).isEmpty();
    }

  }

  @Nested
  class Group {

    @Test
    void testCognitoGroups() {
      final var jwt = JWT.create()
          .withClaim(
              LandlordJwtProcessor.CLAIM_COGNITO_GROUPS,
              List.of(
                  "tenant-e00c298a-db1f-4d8d-8173-e3180a687446-admin",
                  "tenant-e00c298a-db1f-4d8d-8173-e3180a687446-marketing"
              )
          )
          .sign(Algorithm.HMAC256("secret"));

      final var input = JWT.decode(jwt);

      harness.process(input);

      Truth.assertThat(currentUser()).isEmpty();
      Truth.assertThat(currentTenant()).isEmpty();
      Truth.assertThat(currentGroup()).hasValue("admin");

      Truth.assertThat(impersonatedByUser()).isEmpty();
      Truth.assertThat(impersonatedByTenant()).isEmpty();
      Truth.assertThat(impersonatedByGroup()).isEmpty();
    }

    @Test
    void testEmptyCognitoGroups() {
      final var jwt = JWT.create()
          .withClaim(
              LandlordJwtProcessor.CLAIM_COGNITO_GROUPS,
              List.of()
          )
          .sign(Algorithm.HMAC256("secret"));

      final var input = JWT.decode(jwt);

      harness.process(input);

      Truth.assertThat(currentUser()).isEmpty();
      Truth.assertThat(currentTenant()).isEmpty();
      Truth.assertThat(currentGroup()).isEmpty();

      Truth.assertThat(impersonatedByUser()).isEmpty();
      Truth.assertThat(impersonatedByTenant()).isEmpty();
      Truth.assertThat(impersonatedByGroup()).isEmpty();
    }

    @Test
    void testDecodeImpersonatedTenant() {
      final var jwt = JWT.create()
          .withClaim(
              LandlordJwtProcessor.CLAIM_COGNITO_GROUPS,
              List.of(
                  "tenant-e00c298a-db1f-4d8d-8173-e3180a687446-admin",
                  "tenant-e00c298a-db1f-4d8d-8173-e3180a687446-marketing"
              )
          )
          .withClaim(
              LandlordJwtProcessor.CLAIM_IMPERSONATE_GROUP,
              "tenant-e00c298a-db1f-4d8d-8173-e3180a687446-guest"
          )
          .sign(Algorithm.HMAC256("secret"));

      final var input = JWT.decode(jwt);

      harness.process(input);

      Truth.assertThat(currentUser()).isEmpty();
      Truth.assertThat(currentTenant()).isEmpty();
      Truth.assertThat(currentGroup()).hasValue("guest");

      Truth.assertThat(impersonatedByUser()).isEmpty();
      Truth.assertThat(impersonatedByTenant()).isEmpty();
      Truth.assertThat(impersonatedByGroup()).hasValue("admin");
    }

  }

}
