package dev.apres.scaffolding.context;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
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
  void testAuthContext() throws Exception {
    AuthContext.get().authenticated(new Token("bearer", "token"), new User("user1", "tenant1"));
    mdc.verify(() -> MDC.put("auth.user", "user1"));
    mdc.verify(() -> MDC.put("auth.tenant", "tenant1"));
    Truth.assertThat(AuthContext.get().user()).hasValue("user1");
    Truth.assertThat(AuthContext.get().tenant()).hasValue("tenant1");
    Truth.assertThat(AuthContext.get().scheme()).hasValue("bearer");
    Truth.assertThat(AuthContext.get().token()).hasValue("token");
  }

}
