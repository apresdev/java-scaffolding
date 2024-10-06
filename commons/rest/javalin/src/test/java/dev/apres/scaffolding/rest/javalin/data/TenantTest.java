package dev.apres.scaffolding.rest.javalin.data;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

class TenantTest {

  @Test
  void testOf() {
    Truth.assertThat(Tenant.of("foo").id()).isEqualTo("foo");
  }

}
