package dev.apres.scaffolding.rest.auth;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest._RestRequest;
import dev.apres.scaffolding.rest.auth.NoAuthModule.NoAuthzModule;
import dev.apres.scaffolding.test.BaseTest;

class NoAuthModuleTest extends BaseTest {

  @Test
  void testNoopAuthenticationHandler() throws Exception {
    Assertions.assertDoesNotThrow(() -> NoAuthModule.provideNoopAuthenticationHandler().authenticate(_RestRequest.builder().path("/test").build()));
  }

  @Test
  void testNoopAuthorizationHandler() throws Exception {
    Assertions.assertDoesNotThrow(() -> NoAuthzModule.provideNoopAuthorizationHandler().authorize(_RestRequest.builder().path("/test").build()));
  }

}
