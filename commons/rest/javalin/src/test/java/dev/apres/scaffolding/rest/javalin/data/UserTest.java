package dev.apres.scaffolding.rest.javalin.data;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.test.BaseTest;

class UserTest extends BaseTest {

  @AfterEach
  void afterEach() throws Exception {
    Context.reset();
  }

  @Test
  void testOfAuthContextTenantNotSet() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, User::of);
  }

  @Test
  void testOfAuthContext() throws Exception {
    AuthContext.get().user("foo");
    Truth.assertThat(User.of().id()).isEqualTo("foo");
  }

}
