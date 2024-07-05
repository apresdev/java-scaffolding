package dev.apres.scaffolding.util;

import java.util.List;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class FirstsTest extends BaseTest implements TestUtilities {

  @Test
  void testFirstNonNull() throws Exception {
    Truth.assertThat(Firsts.nonNull(null, "a", "b")).hasValue("a");
  }

  @Test
  void testFirstNonNullInList() throws Exception {
    List<String> list = Lists.newArrayList();
    list.add(null);
    list.add("a");
    list.add("b");
    Truth.assertThat(Firsts.nonNull(list)).hasValue("a");
  }

  @Test
  void testFirstNonNullAllNulls() throws Exception {
    Truth.assertThat(Firsts.nonNull(null, null)).isEmpty();
  }

  @Test
  void testFirstMatching() throws Exception {
    Truth.assertThat(Firsts.matching("a"::equals, "b", "a", "c")).hasValue("a");
  }

  @Test
  void testFirstMatchingNoMatch() throws Exception {
    Truth.assertThat(Firsts.matching("a"::equals, "b", "c")).isEmpty();
  }

}
