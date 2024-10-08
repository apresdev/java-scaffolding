package dev.apres.scaffolding.db.dynamodb;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.testcontainers.shaded.org.checkerframework.checker.nullness.qual.Nullable;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbConfigTest extends BaseTest {

  @ParameterizedTest
  @MethodSource("missingKeys")
  void testMissingKeys(@Nullable final String accessKey, @Nullable final String secretKey) {
    assertDoesNotThrow(
        () -> _DynamoDbConfig.builder()
            .name("myConnector")
            .table("myTable")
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
        () -> _DynamoDbConfig.builder()
            .name("myConnector")
            .table("myTable")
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
        () -> _DynamoDbConfig.builder()
            .name("myConnector")
            .table("myTable")
            .region("us-east-1")
            .secretKey("my.secret.key")
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("you must specify a accessKey when supplying secretKey.");

  }

  @Test
  void testInitConditionsNotMetInvalidTable() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _DynamoDbConfig.builder()
            .name("myConnector")
            .table("my")
            .region("us-east-1")
            .secretKey("my.secret.key")
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "DynamoDb table names must be between 3 and 255 characters and must only contain alpha, numeric, underscore, hyphens, or dots"
        );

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
