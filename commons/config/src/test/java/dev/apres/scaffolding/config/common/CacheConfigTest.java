package dev.apres.scaffolding.config.common;

import dev.apres.scaffolding.config.TestConfig;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

class CacheConfigTest extends BaseTest implements TestConfig<CacheConfig> {

  @Override
  public InstanceWrapper<CacheConfig> instances() {
    return new InstanceWrapper<>(
        () -> _CacheConfig.builder().size(1_000L).ttl(new UnitQuantity<>(1, DurationUnit.HOUR)).build(),
        _CacheConfig.builder().size(1_000_000L).ttl(new UnitQuantity<>(1, DurationUnit.DAY)).build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           size: 1000
           ttl: 1h
           """;
  }

}
