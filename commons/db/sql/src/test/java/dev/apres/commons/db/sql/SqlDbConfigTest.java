package dev.apres.scaffolding.db.sql;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.TestConfig;
import dev.apres.scaffolding.test.BaseTest;

@SuppressWarnings("unchecked")
class SqlDbConfigTest extends BaseTest implements TestConfig<TestSqlConfig> {

  @Override
  public InstanceWrapper<TestSqlConfig> instances() {
    return new InstanceWrapper<>(
        () -> _TestSqlConfig.builder()
            .name("test1")
            .protocol("proto1")
            .host("localhost")
            .port(1234)
            .database("db")
            .username("test")
            .password("secret")
            .putProperty("k1", "v1")
            .build(),
        _TestSqlConfig.builder()
            .name("test2")
            .protocol("proto2")
            .host("localhost")
            .putNested("child", Map.of("port", 1234))
            .build()
    );
  }

  @Override
  public String[] equalsIgnoredFields() {
    return new String[] { "publisher", "children" };
  }

  @Override
  public Flags flags() {
    return TestConfig.super.flags().allowNulls();
  }

  @Override
  public Class<TestSqlConfig> inferTestedClass() {
    return TestSqlConfig.class;
  }

  @Override
  public String serialized() {
    return """
           --- !<test>
           name: test1
           protocol: proto1
           host: localhost
           port: 1234
           database: db
           user: test
           password: secret
           properties:
             k1: v1
           """;
  }

  @Test
  void testJdbcUrl() throws Exception {
    Truth.assertThat(instances().instance1().jdbcUrl()).isEqualTo("jdbc:proto1://localhost:1234/db");
  }

  @Test
  void testBasicJdbcUrl() throws Exception {
    Truth.assertThat(instances().otherInstance().jdbcUrl()).isEqualTo("jdbc:proto2://localhost");
  }

}
