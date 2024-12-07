package dev.apres.scaffolding.rest.javalin.data;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.exception.UnsupportedBranchException;

class TenantTest {

  @AfterEach
  void afterEach() throws Exception {
    Context.reset();
  }

  @Test
  void testOf() {
    Truth.assertThat(Tenant.of("foo").id()).isEqualTo("foo");
  }

  @Test
  void testOfAuthContextTenantNotSet() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, Tenant::of);
  }

  @Test
  void testOfAuthContext() throws Exception {
    AuthContext.get().tenant("foo");
    Truth.assertThat(Tenant.of().id()).isEqualTo("foo");
  }

}
