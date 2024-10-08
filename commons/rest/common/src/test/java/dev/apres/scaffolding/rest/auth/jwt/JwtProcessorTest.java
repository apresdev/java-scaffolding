package dev.apres.scaffolding.rest.auth.jwt;

import javax.annotation.Nonnull;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class JwtProcessorTest extends BaseTest {

  @Test
  void testDefaultOrder() {
    Truth.assertThat(new TestJwtProcessor().order()).isEqualTo(0);
  }

  class TestJwtProcessor implements JwtProcessor {

    @Override
    public void process(@Nonnull final DecodedJWT jwt) {
      // Do nothing.
    }

  }

}
