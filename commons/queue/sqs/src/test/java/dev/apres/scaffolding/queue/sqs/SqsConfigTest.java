package dev.apres.scaffolding.queue.sqs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.testcontainers.shaded.org.checkerframework.checker.nullness.qual.Nullable;

import dev.apres.scaffolding.config.TestConfig;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class SqsConfigTest extends BaseTest implements TestConfig<SqsConfig> {

  @Override
  public InstanceWrapper<SqsConfig> instances() {
    return new InstanceWrapper<>(
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myQueue")
            .region("us-east-1")
            .build(),
        _SqsConfig.builder()
            .name("myConnector2")
            .queue("myQueue2")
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
           queue: myQueue
           region: us-east-1
           state: on
           """;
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
  public Class<SqsConfig> inferTestedClass() {
    return SqsConfig.class;
  }

  @ParameterizedTest
  @MethodSource("missingKeys")
  void testMissingKeys(@Nullable final String accessKey, @Nullable final String secretKey) {
    assertDoesNotThrow(
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myTable")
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
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myTable")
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
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myQueue")
            .region("us-east-1")
            .secretKey("my.secret.key")
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("you must specify a accessKey when supplying secretKey.");

  }

  @ParameterizedTest
  @MethodSource("validBatchSizes")
  void testBatchSize(final Integer batchSize) {
    assertDoesNotThrow(
        () -> {
          final var config = _SqsConfig.builder()
              .name("myConnector")
              .queue("myQueue")
              .region("us-east-1")
              .batchSize(batchSize)
              .build();

          Truth.assertThat(config.batchSize()).isEqualTo(batchSize);
        }

    );
  }

  @Test
  void testInitConditionsNotMetNegativeBatchSize() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myQueue")
            .region("us-east-1")
            .batchSize(-1)
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("batchSize must be non-negative");

  }

  @Test
  void testInitConditionsNotMetBatchSizeTooLarge() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myQueue")
            .region("us-east-1")
            .batchSize(11)
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("batchSize must be less than or equal to 10");

  }

  @ParameterizedTest
  @MethodSource("validWaitTimeSeconds")
  void testWaitTimeSeconds(final Integer waitTimeSeconds) {
    assertDoesNotThrow(
        () -> {
          final var config = _SqsConfig.builder()
              .name("myConnector")
              .queue("myQueue")
              .region("us-east-1")
              .waitTimeSeconds(waitTimeSeconds)
              .build();

          Truth.assertThat(config.waitTimeSeconds()).isEqualTo(waitTimeSeconds);
        }
    );
  }

  @Test
  void testInitConditionsNotMetNegativeWaitTimeSeconds() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myQueue")
            .region("us-east-1")
            .waitTimeSeconds(-1)
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("waitTimeSeconds must be non-negative");

  }

  @Test
  void testInitConditionsNotMetWaitTimeSecondsTooLarge() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> _SqsConfig.builder()
            .name("myConnector")
            .queue("myQueue")
            .region("us-east-1")
            .waitTimeSeconds(21)
            .build()
    );

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo("waitTimeSeconds must be less than or equal to 20");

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

  static final Stream<Arguments> validBatchSizes() {
    return IntStream.rangeClosed(1, 10)
        .mapToObj(Arguments::of);
  }

  static final Stream<Arguments> validWaitTimeSeconds() {
    return IntStream.rangeClosed(1, 20)
        .mapToObj(Arguments::of);
  }

}
