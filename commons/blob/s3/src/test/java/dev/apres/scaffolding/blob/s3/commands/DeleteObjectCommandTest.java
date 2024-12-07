package dev.apres.scaffolding.blob.s3.commands;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class DeleteObjectCommandTest extends BaseTest {

  @Mock
  S3Config config;

  @Mock
  S3Client s3;

  @Test
  void testConstructorNullConfig() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new DeleteObjectCommand(s3, null, "path")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("config must not be null");
  }

  @Test
  void testConstructorNullClient() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new DeleteObjectCommand(null, config, "path")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("receiver must not be null");
  }

  @Test
  void testConstructorNullPath() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new DeleteObjectCommand(s3, config, null)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
  }

  @Test
  void testConstructorEmptyPath() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new DeleteObjectCommand(s3, config, "")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be empty");
  }

  @Test
  void testInvoke() {

    doReturn("testBucket").when(config).bucket();

    new DeleteObjectCommand(s3, config, "testPath").invoke();

    verify(s3, times(1)).deleteObject(argThat((ArgumentMatcher<DeleteObjectRequest>) t -> {
      Truth.assertThat(t.bucket()).isEqualTo("testBucket");
      Truth.assertThat(t.key()).isEqualTo("testPath");
      return true;
    }));

  }

}
