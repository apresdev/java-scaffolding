package dev.apres.scaffolding.blob.s3.commands;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import dev.apres.scaffolding.blob.UploadObjectRequest;
import dev.apres.scaffolding.blob._UploadObjectRequest;
import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.blob.s3._S3Config;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.test.BaseTest;

class PrepareUploadCommandTest extends BaseTest {

  @Mock
  S3Config config;

  @Mock
  S3Presigner preSigner;

  @Mock
  UploadObjectRequest request;

  @Test
  void testConstructorNullConfig() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PrepareUploadCommand(preSigner, null, request)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("config must not be null");
  }

  @Test
  void testConstructorNullPresigner() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PrepareUploadCommand(null, config, request)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("receiver must not be null");
  }

  @Test
  void testConstructorNullRequest() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PrepareUploadCommand(preSigner, config, null)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("request must not be null");
  }

  @Test
  void testInvoke() throws MalformedURLException {

    final var response = mock(PresignedPutObjectRequest.class);
    final var url = new URL("http://localhost:1234");

    doReturn("testBucket").when(config).bucket();
    doReturn(response).when(preSigner).presignPutObject(any(PutObjectPresignRequest.class));
    doReturn(url).when(response).url();

    final var config = _S3Config.builder()
        .name("myTest")
        .region("us-east-1")
        .bucket("my-test-bucket")
        .preSignDuration(Duration.ofMinutes(3))
        .build();

    final var request = _UploadObjectRequest.builder()
        .path("/my/test/path")
        .contentType("image/bmp")
        .contentLength(58_464_684L)
        .contentMd5("asdfasd546asdf46")
        .build();

    final var preparedUploadEndpoint = new PrepareUploadCommand(preSigner, config, request).invoke();

    Truth.assertThat(preparedUploadEndpoint.method()).isEqualTo(HttpMethod.PUT);
    Truth.assertThat(preparedUploadEndpoint.url().toString()).isEqualTo("http://localhost:1234");

    verify(preSigner, times(1))
        .presignPutObject(
            argThat(
                (ArgumentMatcher<PutObjectPresignRequest>) t -> {
                  Truth.assertThat(t.signatureDuration()).isEqualTo(Duration.ofMinutes(3));

                  Truth.assertThat(t.putObjectRequest().bucket()).isEqualTo("my-test-bucket");
                  Truth.assertThat(t.putObjectRequest().key()).isEqualTo("/my/test/path");
                  Truth.assertThat(t.putObjectRequest().contentEncoding()).isNull();
                  Truth.assertThat(t.putObjectRequest().contentType()).isEqualTo("image/bmp");
                  Truth.assertThat(t.putObjectRequest().contentLength()).isEqualTo(58_464_684L);
                  Truth.assertThat(t.putObjectRequest().contentMD5()).isEqualTo("asdfasd546asdf46");
                  return true;
                }
            )
        );
  }

  @Test
  void testInvokeWithContentEncoding() throws MalformedURLException {

    final var response = mock(PresignedPutObjectRequest.class);
    final var url = new URL("http://localhost:1234");

    doReturn("testBucket").when(config).bucket();
    doReturn(response).when(preSigner).presignPutObject(any(PutObjectPresignRequest.class));
    doReturn(url).when(response).url();

    final var config = _S3Config.builder()
        .name("myTest")
        .region("us-east-1")
        .bucket("my-test-bucket")
        .preSignDuration(Duration.ofMinutes(3))
        .build();

    final var request = _UploadObjectRequest.builder()
        .path("/my/test/path")
        .contentType("image/bmp")
        .contentLength(58_464_684L)
        .contentEncoding("gzip")
        .contentMd5("asdfasd546asdf46")
        .build();

    final var preparedUploadEndpoint = new PrepareUploadCommand(preSigner, config, request).invoke();

    Truth.assertThat(preparedUploadEndpoint.method()).isEqualTo(HttpMethod.PUT);
    Truth.assertThat(preparedUploadEndpoint.url().toString()).isEqualTo("http://localhost:1234");

    verify(preSigner, times(1))
        .presignPutObject(
            argThat(
                (ArgumentMatcher<PutObjectPresignRequest>) t -> {
                  Truth.assertThat(t.signatureDuration()).isEqualTo(Duration.ofMinutes(3));

                  Truth.assertThat(t.putObjectRequest().bucket()).isEqualTo("my-test-bucket");
                  Truth.assertThat(t.putObjectRequest().key()).isEqualTo("/my/test/path");
                  Truth.assertThat(t.putObjectRequest().contentType()).isEqualTo("image/bmp");
                  Truth.assertThat(t.putObjectRequest().contentEncoding()).isEqualTo("gzip");
                  Truth.assertThat(t.putObjectRequest().contentLength()).isEqualTo(58_464_684L);
                  Truth.assertThat(t.putObjectRequest().contentMD5()).isEqualTo("asdfasd546asdf46");
                  return true;
                }
            )
        );
  }

}
