package dev.apres.scaffolding.rest.javalin.blob;

import com.google.common.truth.Truth;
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
            .prefix("test/")
            .maxLength(new UnitQuantity<>(123, ByteUnit.KIBI))
            .addContentType("text/*")
            .addContentType("binary/*")
            .build(),
        _BlobConfig.builder()
            .prefix("/test")
            .maxLength(new UnitQuantity<>(45, ByteUnit.MEGA))
            .addContentType("image/*")
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           prefix: test/
           maxLength: 123 KiB
           contentTypes:
             - text/*
             - binary/*
           """;
  }

  @Test
  void testBadContentType() throws Exception {
    Assertions.assertThrows(IllegalArgumentException.class, () -> _BlobConfig.builder()
        .prefix("test")
        .maxLength(new UnitQuantity<>(123, ByteUnit.KIBI))
        .addContentType("not a content type")
        .build());
  }

  @Test
  void testNormalizedPrefix() throws Exception {
    Truth.assertThat(instances().instance1().normalizedPrefix()).isEqualTo("test/");
    Truth.assertThat(instances().otherInstance().normalizedPrefix()).isEqualTo("test/");
  }

}
