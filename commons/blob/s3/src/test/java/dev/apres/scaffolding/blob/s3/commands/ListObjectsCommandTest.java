package dev.apres.scaffolding.blob.s3.commands;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.paginators.ListObjectsV2Iterable;

import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class ListObjectsCommandTest extends BaseTest {

  @Mock
  S3Config config;

  @Mock
  S3Client s3;

  @Test
  void testConstructorNullConfig() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ListObjectsCommand(s3, null, "path", null)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("config must not be null");
  }

  @Test
  void testConstructorNullClient() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ListObjectsCommand(null, config, "path", null)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("receiver must not be null");
  }

  @Test
  void testConstructorNullPath() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ListObjectsCommand(s3, config, null, null)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
  }

  @Test
  void testConstructorEmptyPath() {
    assertDoesNotThrow(
        () -> new ListObjectsCommand(s3, config, "", null)
    );
  }

  @Test
  void testInvokeStartAfter() {

    final var response = mock(ListObjectsV2Iterable.class);

    doReturn("testBucket").when(config).bucket();
    doReturn(response).when(s3).listObjectsV2Paginator(any(ListObjectsV2Request.class));
    doReturn(Stream.of()).when(response).stream();

    final var items = new ListObjectsCommand(s3, config, "my/test/path", "foo").invoke().toList();
    Truth.assertThat(items).isEmpty();

    verify(s3, times(1))
        .listObjectsV2Paginator(
            argThat(
                (ArgumentMatcher<ListObjectsV2Request>) t -> {
                  Truth.assertThat(t.bucket()).isEqualTo("testBucket");
                  Truth.assertThat(t.prefix()).isEqualTo("my/test/path");
                  Truth.assertThat(t.startAfter()).isEqualTo("foo");
                  return true;
                }
            )
        );
  }

  @Test
  void testInvoke() {

    final var s3Object = mock(S3Object.class);
    final var resp = mock(ListObjectsV2Response.class);
    final var iterable = mock(ListObjectsV2Iterable.class);

    doReturn("testBucket").when(config).bucket();
    doReturn(iterable).when(s3).listObjectsV2Paginator(any(ListObjectsV2Request.class));
    doReturn(Stream.of(resp)).when(iterable).stream();
    doReturn(List.of(s3Object)).when(resp).contents();

    final var key = "food";
    final var etag = "eTagFood";
    final var lastModified = Instant.now();

    doReturn(key).when(s3Object).key();
    doReturn(etag).when(s3Object).eTag();
    doReturn(lastModified).when(s3Object).lastModified();

    final var items = new ListObjectsCommand(s3, config, "my/test/path", null).invoke().toList();
    Truth.assertThat(items).hasSize(1);

    final var item = items.get(0);
    Truth.assertThat(item.path()).isEqualTo(key);
    Truth.assertThat(item.etag()).isEqualTo(etag);
    Truth.assertThat(item.lastModified()).isEqualTo(ZonedDateTime.ofInstant(lastModified, Dates.DEFAULT_TIME_ZONE));

    verify(s3, times(1))
        .listObjectsV2Paginator(
            argThat(
                (ArgumentMatcher<ListObjectsV2Request>) t -> {
                  Truth.assertThat(t.bucket()).isEqualTo("testBucket");
                  Truth.assertThat(t.prefix()).isEqualTo("my/test/path");
                  Truth.assertThat(t.startAfter()).isNull();
                  return true;
                }
            )
        );
  }

}
