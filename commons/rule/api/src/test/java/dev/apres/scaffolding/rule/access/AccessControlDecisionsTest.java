package dev.apres.scaffolding.rule.access;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class AccessControlDecisionsTest extends BaseTest implements TestUtilities {

  @Test
  void testAllow() {
    Truth.assertThat(AccessControlDecisions.allow().effect()).isEqualTo(Effect.Allow);
  }

  @Test
  void testDeny() {
    Truth.assertThat(AccessControlDecisions.deny().effect()).isEqualTo(Effect.Deny);
  }

}
