package dev.apres.scaffolding.db.duckdb;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.TestInheritedConfig;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

class DuckDbConfigTest extends BaseTest implements TestInheritedConfig<DuckDbConfig> {

  @Override
  public InstanceWrapper<DuckDbConfig> instances() {
    return new InstanceWrapper<>(
        () -> _DuckDbConfig.builder().name("test1").path("test").build(),
        _DuckDbConfig.builder()
            .name("test2")
            .memoryLimit(new UnitQuantity<>(8, ByteUnit.GIGA))
            .initSql("SET mode='test'")
            .putProperty("key", "value")
            .putNested("child", Map.of("memoryLimit", "12GB"))
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           name: test1
           path: test
           """;
  }

  @Test
  void testInitSql() throws Exception {
    Truth.assertThat(instances().instance1().initSql()).isEqualTo("SET timeZone='UTC'");
    Truth.assertThat(instances().otherInstance().initSql()).isEqualTo("SET mode='test';SET timeZone='UTC'");
  }

}
