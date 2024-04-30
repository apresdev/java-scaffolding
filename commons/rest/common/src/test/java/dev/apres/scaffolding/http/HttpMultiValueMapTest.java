package dev.apres.scaffolding.http;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;
import dev.apres.scaffolding.test.BaseTest;

abstract class HttpMultiValueMapTest<M extends HttpMultiValueMap> extends BaseTest implements TestYamlSerializable<M> {

  @Override
  public String serialized() {
    return """
           ---
           k1: v1
           k2: [ v2, v3 ]
           """;
  }

  @Test
  void testOnlyValue() throws Exception {
    Truth.assertThat(instances().instance1().first("k1")).hasValue("v1");
  }

  @Test
  void testFirstValue() throws Exception {
    Truth.assertThat(instances().instance1().first("k2")).hasValue("v2");
  }

  @Test
  void testFirstValueMissing() throws Exception {
    Truth.assertThat(instances().instance1().first("k3")).isEmpty();
  }

  @Test
  void testGet() throws Exception {
    Truth.assertThat(instances().instance1().get("k2")).containsExactly("v2", "v3");
  }

  @Test
  void testNames() throws Exception {
    Truth.assertThat(instances().instance1().names()).containsExactly("k1", "k2");
  }

}
