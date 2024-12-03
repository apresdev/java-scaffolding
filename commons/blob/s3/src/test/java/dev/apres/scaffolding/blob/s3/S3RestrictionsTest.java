package dev.apres.scaffolding.blob.s3;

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

class S3RestrictionsTest extends BaseTest implements TestUtilities {

  @Test
  void testNullTableNames() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> S3Restrictions.bucketName(null)
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "bucket must not be null"
        );
  }

  @ParameterizedTest
  @MethodSource("validBucketNames")
  void testValidTableNames(@Nullable final String input) {
    assertDoesNotThrow(
        () -> S3Restrictions.bucketName(input)
    );
  }

  @ParameterizedTest
  @MethodSource("invalidBucketNames")
  void testInvalidTableNames(@Nullable final String input) {
    assertThrows(
        InvalidArgumentException.class,
        () -> S3Restrictions.bucketName(input)
    );
  }

  public static Stream<Arguments> validBucketNames() {
    return Stream.of(
        Arguments.of("my-test-bucket"),
        Arguments.of("my.test.bucket"),
        Arguments.of("my.test-bucket.2"),
        Arguments.of("x".repeat(3)),
        Arguments.of("x".repeat(63))
    );
  }

  public static Stream<Arguments> invalidBucketNames() {
    return Stream.of(
        Arguments.of("myTestTable"),
        Arguments.of("my..test-bucket.2"),
        Arguments.of("my_test_bucket"),
        Arguments.of("-my-test-bucket"),
        Arguments.of(".my-test-bucket"),
        Arguments.of("my-test-bucket-"),
        Arguments.of("my-test-bucket."),
        Arguments.of("my#invalid"),
        Arguments.of("my@invalid.com"),

        // Formatted to look like IP address
        Arguments.of("192.168.5.4"),

        // Invalid prefixes.
        Arguments.of("xn--bucket"),
        Arguments.of("sthree-bucket"),
        Arguments.of("sthree-configuratorbucket"),
        Arguments.of("amzn-s3-demo-bucket"),

        // Invalid suffixes
        Arguments.of("bucket-s3alias"),
        Arguments.of("bucket--ol-s3"),
        Arguments.of("bucket.mrap"),
        Arguments.of("bucket--x-s3"),

        // Invalid lengths
        Arguments.of("a"),
        Arguments.of("aa"),
        Arguments.of("a".repeat(64))
    );
  }

}
