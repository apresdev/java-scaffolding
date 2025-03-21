package dev.apres.scaffolding.config;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.resolver.Resolver;
import dev.apres.scaffolding.test.BaseTest;

class ConfigResolverTest extends BaseTest {

  private ConfigResolver resolver;

  @BeforeEach
  void beforeEach() throws Exception {
    resolver = new ConfigResolver(_EmptyAppConfig.builder()
                                      .process("test")
                                      .putVariable("var1", "val1")
                                      .putVariable("var2", "val2")
                                      .build());
  }

  @Test
  void testResolveProperty() throws Exception {
    Truth.assertThat(resolver.resolve("${process}")).isEqualTo("test");
  }

  @Test
  void testResolveVariable() throws Exception {
    Truth.assertThat(resolver.resolve("${vars.var1}")).isEqualTo("val1");
    Truth.assertThat(resolver.resolve("${variables.var2}")).isEqualTo("val2");
  }

  @Test
  void testResolveMissing() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> resolver.resolve("${missing}"));
  }

  @Test
  void testResolveCustomMissingBehaviour() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> resolver.resolve("${missing}", Resolver.PRESERVE));
  }

}
