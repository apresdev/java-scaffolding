package dev.apres.scaffolding.rest.javalin.blob;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.TestInheritedConfig;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

class BlobConfigTest extends BaseTest implements TestInheritedConfig<BlobConfig> {

  @Override
  public InstanceWrapper<BlobConfig> instances() {
    return new InstanceWrapper<>(
        () -> _BlobConfig.builder()
            .maxLength(new UnitQuantity<>(123, ByteUnit.KIBI))
            .contentType("text/*")
            .build(),
        _BlobConfig.builder()
            .maxLength(new UnitQuantity<>(45, ByteUnit.MEGA))
            .contentType("image/*")
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           maxLength: 123 KiB
           contentType: text/*
           """;
  }

  @Test
  void testBadContentType() throws Exception {
    Assertions.assertThrows(IllegalArgumentException.class, () -> _BlobConfig.builder()
        .maxLength(new UnitQuantity<>(123, ByteUnit.KIBI))
        .contentType("not a content type")
        .build());
  }

}
