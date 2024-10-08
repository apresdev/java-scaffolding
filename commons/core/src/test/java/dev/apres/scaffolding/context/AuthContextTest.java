package dev.apres.scaffolding.context;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.slf4j.MDC;

import dev.apres.scaffolding.context.AuthContext.Token;
import dev.apres.scaffolding.context.AuthContext.User;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class AuthContextTest extends BaseTest implements TestModelObject<AuthContext> {

  private MockedStatic<MDC> mdc;

  @BeforeEach
  void beforeEach() throws Exception {
    mdc = staticMock(MDC.class);
  }

  @Override
  public InstanceWrapper<AuthContext> instances() {
    AuthContext other = new AuthContext();
    other.user("test");
    return new InstanceWrapper<>(
        () -> {
          AuthContext context = new AuthContext();
          context.authenticated(new Token("bearer", "token"), new User("user"));
          return context;
        },
        other
    );
  }

  @Test
  void testAuthContext() {
    AuthContext.get().authenticated(new Token("bearer", "token"), new User("user1", "tenant1"));
    mdc.verify(() -> MDC.put("auth.user", "user1"));
    mdc.verify(() -> MDC.put("auth.tenant", "tenant1"));
    Truth.assertThat(AuthContext.get().user()).hasValue("user1");
    Truth.assertThat(AuthContext.get().tenant()).hasValue("tenant1");
    Truth.assertThat(AuthContext.get().scheme()).hasValue("bearer");
    Truth.assertThat(AuthContext.get().token()).hasValue("token");
    Truth.assertThat(AuthContext.get().group()).isEmpty();
  }

  @Test
  void testGroup() {
    Truth.assertThat(AuthContext.get().group()).isEmpty();
    AuthContext.get().group(null);
    Truth.assertThat(AuthContext.get().group()).isEmpty();

    AuthContext.get().group("myGroup");
    mdc.verify(() -> MDC.put("auth.group", "myGroup"));
    Truth.assertThat(AuthContext.get().group()).hasValue("myGroup");
  }

  @Nested
  class Impersonation {

    @Test
    void testUser() {
      Truth.assertThat(AuthContext.get().impersonatedBy().user()).isEmpty();
      Truth.assertThat(AuthContext.get().user()).isEmpty();
      AuthContext.get().user("actual");
      mdc.verify(() -> MDC.put("auth.user", "actual"));
      Truth.assertThat(AuthContext.get().user()).hasValue("actual");

      AuthContext.get().impersonate().user("impersonated");
      mdc.verify(() -> MDC.put("auth.user", "impersonated"));
      mdc.verify(() -> MDC.put("auth.impersonatedBy.user", "actual"));
      Truth.assertThat(AuthContext.get().user()).hasValue("impersonated");
      Truth.assertThat(AuthContext.get().impersonatedBy().user()).hasValue("actual");
    }

    @Test
    void testTenant() {
      Truth.assertThat(AuthContext.get().impersonatedBy().tenant()).isEmpty();
      Truth.assertThat(AuthContext.get().tenant()).isEmpty();
      AuthContext.get().tenant("actual");
      mdc.verify(() -> MDC.put("auth.tenant", "actual"));
      Truth.assertThat(AuthContext.get().tenant()).hasValue("actual");

      AuthContext.get().impersonate().tenant("impersonated");
      mdc.verify(() -> MDC.put("auth.tenant", "impersonated"));
      mdc.verify(() -> MDC.put("auth.impersonatedBy.tenant", "actual"));
      Truth.assertThat(AuthContext.get().tenant()).hasValue("impersonated");
      Truth.assertThat(AuthContext.get().impersonatedBy().tenant()).hasValue("actual");
    }

    @Test
    void testGroup() {
      Truth.assertThat(AuthContext.get().impersonatedBy().group()).isEmpty();
      Truth.assertThat(AuthContext.get().user()).isEmpty();
      AuthContext.get().group("actual");
      mdc.verify(() -> MDC.put("auth.group", "actual"));
      Truth.assertThat(AuthContext.get().group()).hasValue("actual");

      AuthContext.get().impersonate().group("impersonated");
      mdc.verify(() -> MDC.put("auth.group", "impersonated"));
      mdc.verify(() -> MDC.put("auth.impersonatedBy.group", "actual"));
      Truth.assertThat(AuthContext.get().group()).hasValue("impersonated");
      Truth.assertThat(AuthContext.get().impersonatedBy().group()).hasValue("actual");
    }

  }

}
