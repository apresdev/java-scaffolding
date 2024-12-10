package dev.apres.scaffolding.rest.javalin.blob;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.stream.Stream;

import com.google.common.hash.Hashing;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.TestConfig;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.blob.BlobStoreConfig;
import dev.apres.scaffolding.blob.BlobStoreConnector;
import dev.apres.scaffolding.blob.BlobStoreConnectorFactory;
import dev.apres.scaffolding.blob._PreparedUploadEndpoint;
import dev.apres.scaffolding.blob._UploadObjectRequest;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

class FileUploadEndpointTest extends TestRest {

  @SuppressWarnings("deprecated")
  private static final String MD5 = Base64.getEncoder().encodeToString(Hashing.md5().hashBytes("test".getBytes(StandardCharsets.UTF_8)).asBytes());

  @Mock
  private BlobStoreConnectorFactory connectorFactory;
  @Mock
  private BlobStoreConnector connector;

  private FileUploadEndpoint endpoint;
  private Javalin app;

  @BeforeEach
  void beforeEach() throws Exception {
    var config = _TestBlobConfig.builder().name("test").build();
    when(connectorFactory.connector(config)).thenReturn(connector);
    var maxLength = new UnitQuantity<>(100, ByteUnit.KILO);
    endpoint = new FileUploadEndpoint(
        connectorFactory,
        config,
        _BlobConfig.builder()
            .prefix("blob")
            .maxLength(maxLength)
            .addContentType("*/*")
            .putChild("text/.*", _BlobConfig.builder().prefix("blob").addContentType("text/*").maxLength(maxLength).build())
            .putChild("img/.*", _BlobConfig.builder().prefix("blob").addContentType("image/*").maxLength(maxLength).build())
            .build()
    );
    app = createJavalinApp();
    app.post("/upload/text/{id}", ctx -> endpoint.uploadRequest(ctx));
    app.post("/upload/img/{id}", ctx -> endpoint.uploadRequest(ctx));
  }

  @ParameterizedTest
  @MethodSource("uploadRequests")
  void testUploadRequest(String path, long length, String contentType, String md5) throws Exception {
    when(connector.prepareUpload(_UploadObjectRequest.builder()
                                     .path("blob/" + path)
                                     .contentType(contentType)
                                     .contentLength(length)
                                     .contentMd5(md5)
                                     .build()))
        .thenReturn(_PreparedUploadEndpoint.builder()
                        .method(HttpMethod.POST)
                        .url(new URL(Messages.format("https://blob.store/blob/{}?key=abc123", path)))
                        .build());
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.post(
          "/upload/" + path,
          Map.of(
              "contentType", contentType,
              "contentLength", length,
              "contentMD5", md5
          )
      );
      assertResponse(response, 200,
                     Messages.format(
                         """
                         {"status":"success","data":{"id":"blob/{}","method":"POST","url":"https://blob.store/blob/{}?key=abc123"}}\
                         """,
                         path, path
                     )
      );
    });
  }

  @Test
  void testUploadRequestTooLarge() throws Exception {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.post(
          "/upload/text/fail",
          Map.of(
              "contentType", "text/plain",
              "contentLength", 1000L * 1000L * 1000L,
              "contentMD5", "md5"
          )
      );
      assertResponse(response, 400,
                     """
                     {"status":"failure","data":[{"message":"file-too-large",\
                     "description":"The upload request file size (1000000000) is greater than the maximum allowed size (100 KB)"}]}\
                     """
      );
    });
  }

  @Test
  void testUploadRequestBadContentType() throws Exception {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.post(
          "/upload/text/fail",
          Map.of(
              "contentType", "bad/type",
              "contentLength", 123,
              "contentMD5", "md5"
          )
      );
      assertResponse(response, 400,
                     """
                     {"status":"failure","data":[{"message":"bad-content-type",\
                     "description":"The upload request with content-type 'bad/type' doesn't match one of the expected content-types: [text/*]"}]}\
                     """
      );
    });
  }

  @Test
  void testUploadRequestBadMd5() throws Exception {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.post(
          "/upload/text/fail",
          Map.of(
              "contentType", "text/plain",
              "contentLength", 123,
              "contentMD5", "md5"
          )
      );
      assertResponse(response, 400,
                     """
                     {"status":"failure","data":[{"message":"invalid-md5",\
                     "description":"The provided MD5 is not a valid MD5 hash: md5"}]}\
                     """
      );
    });
  }

  private static Stream<Arguments> uploadRequests() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("text/test", 23L, "text/plain", MD5))
        .add(Arguments.of("img/test", 456L, "image/png", MD5))
        .build();
  }

  @Model
      /* default */ interface TestBlobConfig extends BlobStoreConfig {}

}
