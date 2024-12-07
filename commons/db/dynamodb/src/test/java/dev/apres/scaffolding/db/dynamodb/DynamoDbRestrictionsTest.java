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
import dev.apres.scaffolding.test.TestUtilities;

class DynamoDbRestrictionsTest extends BaseTest implements TestUtilities {

  @Test
  void testNullTableNames() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> DynamoDbRestrictions.tableName(null)
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "table must not be null"
        );
  }

  @ParameterizedTest
  @MethodSource("validTableNames")
  void testValidTableNames(@Nullable final String input) {
    assertDoesNotThrow(
        () -> DynamoDbRestrictions.tableName(input)
    );
  }

  @ParameterizedTest
  @MethodSource("invalidTableNames")
  void testInvalidTableNames(@Nullable final String input) {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> DynamoDbRestrictions.tableName(input)
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "DynamoDb table names must be between 3 and 255 characters and must only contain alpha, numeric, underscore, hyphens, or dots"
        );
  }

  public static Stream<Arguments> validTableNames() {
    return Stream.of(
        Arguments.of("myTestTable"),
        Arguments.of("my-test-table"),
        Arguments.of("my_test_table"),
        Arguments.of("my.test.table"),
        Arguments.of("my_test-table.2"),
        Arguments.of("x".repeat(3)),
        Arguments.of("x".repeat(255))
    );
  }

  public static Stream<Arguments> invalidTableNames() {
    return Stream.of(
        Arguments.of("a"),
        Arguments.of("aa"),
        Arguments.of("my#invalid"),
        Arguments.of("my@invalid.com"),
        Arguments.of("a".repeat(256))
    );
  }

}
