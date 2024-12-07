package dev.apres.scaffolding.cloud.aws;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import javax.annotation.Nullable;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class AwsConfigTest extends BaseTest {

  @ParameterizedTest
  @MethodSource("missingKeys")
  void testMissingKeys(@Nullable final String accessKey, @Nullable final String secretKey) {
    assertDoesNotThrow(
        () -> _AwsConfig.builder()
            .name("myConnector")
            .region("us-east-1")
            .accessKey(accessKey)
            .secretKey(secretKey)
            .build()
    );
  }

  @Test
  void testInitConditionsNotMetSecretKey() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _AwsConfig.builder()
            .name("myConnector")
            .region("us-east-1")
            .accessKey("my.access.key")
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("you must specify a secretKey when supplying accessKey.");

  }

  @Test
  void testInitConditionsNotMetAccessKey() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _AwsConfig.builder()
            .name("myConnector")
            .region("us-east-1")
            .secretKey("my.secret.key")
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("you must specify a accessKey when supplying secretKey.");

  }

  static final Stream<Arguments> missingKeys() {
    return Stream.of(
        Arguments.of(null, ""),
        Arguments.of(null, null),
        Arguments.of("", ""),
        Arguments.of("", null),
        Arguments.of(null, "  "),
        Arguments.of(null, null),
        Arguments.of("  ", "  "),
        Arguments.of("  ", null)
    );
  }

}
