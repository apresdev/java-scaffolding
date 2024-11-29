package dev.apres.scaffolding.blob.s3;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.TestInheritedConfig;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class S3ConfigTest extends BaseTest implements TestInheritedConfig<S3Config> {

  @Override
  public InstanceWrapper<S3Config> instances() {
    return new InstanceWrapper<>(
        () -> _S3Config.builder()
            .name("myConnector")
            .bucket("my-bucket")
            .region("us-east-1")
            .build(),
        _S3Config.builder()
            .name("myConnector2")
            .bucket("my-bucket-2")
            .region("us-east-2")
            .accessKey("access")
            .secretKey("secret")
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           name: myConnector
           bucket: my-bucket
           region: us-east-1
           """;
  }

  @Test
  void testInitConditionsNotMetInvalidTable() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _S3Config.builder()
            .name("myConnector")
            .bucket("my")
            .region("us-east-1")
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "S3 bucket names must be between 3 and 63 characters long, and can contain only lower-case characters, numbers, periods, and dashes"
        );

  }

}
