package dev.apres.scaffolding.blob.s3.commands;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.test.BaseTest;

class PutObjectCommandTest extends BaseTest {

  @Mock
  S3Config config;

  @Mock
  S3Client s3;

  @Test
  void testConstructorNullConfig() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PutObjectCommand(s3, null, "path", IoSuppliers.input(Paths.get("file")), "text/plain")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("config must not be null");
  }

  @Test
  void testConstructorNullClient() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PutObjectCommand(null, config, "path", IoSuppliers.input(Paths.get("file")), "text/plain")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("receiver must not be null");
  }

  @Test
  void testConstructorNullPath() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PutObjectCommand(s3, config, null, IoSuppliers.input(Paths.get("file")), "text/plain")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
  }

  @Test
  void testConstructorNullContent() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PutObjectCommand(s3, config, "path", null, "text/plain")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("content must not be null");
  }

  @Test
  void testConstructorNullContentType() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PutObjectCommand(s3, config, "path", IoSuppliers.input(Paths.get("file")), null)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("content type must not be null");
  }

  @Test
  void testConstructorEmptyPath() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PutObjectCommand(s3, config, "", IoSuppliers.input(Paths.get("file")), "text/plain")
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be empty");
  }

  @Test
  void testInvoke() throws Exception {
    byte[] data = "data".getBytes(StandardCharsets.UTF_8);

    doReturn("testBucket").when(config).bucket();

    new PutObjectCommand(s3, config, "testPath", IoSuppliers.from(new ByteArrayInputStream(data)), "text/plain").invoke();

    ArgumentCaptor<RequestBody> bodyCaptor = ArgumentCaptor.forClass(RequestBody.class);
    verify(s3, times(1)).putObject(
        argThat((ArgumentMatcher<PutObjectRequest>) t -> {
          Truth.assertThat(t.bucket()).isEqualTo("testBucket");
          Truth.assertThat(t.key()).isEqualTo("testPath");
          return true;
        }),
        bodyCaptor.capture()
    );
    Truth.assertThat(bodyCaptor.getAllValues()).hasSize(1);
    Truth.assertThat(bodyCaptor.getValue().contentStreamProvider().newStream().readAllBytes()).isEqualTo(data);
    Truth.assertThat(bodyCaptor.getValue().contentType()).isEqualTo("text/plain");
  }

}
