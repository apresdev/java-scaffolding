package dev.apres.scaffolding.resolver;

import com.google.common.truth.Truth;
import com.google.re2j.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class RegexResolverTest extends BaseTest {

  private RegexResolver resolver;

  @BeforeEach
  void beforeEach() throws Exception {
    resolver = new RegexResolver(Pattern.compile("([0-9]+)"), m -> String.valueOf(10 * Integer.valueOf(m.group(1))));
  }

  @Test
  void testResolve() throws Exception {
    Truth.assertThat(resolver.resolve("abc 123 456")).isEqualTo("abc 1230 4560");
  }

  @Test
  void testResolveNoMatch() throws Exception {
    Truth.assertThat(resolver.resolve("abc")).isEqualTo("abc");
  }

}
