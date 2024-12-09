package dev.apres.scaffolding.rest.javalin.blob;

import java.net.URL;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.net.MediaType;
import io.javalin.http.Context;

import dev.apres.scaffolding.blob.BlobStoreConfig;
import dev.apres.scaffolding.blob.BlobStoreConnector;
import dev.apres.scaffolding.blob.BlobStoreConnectorFactory;
import dev.apres.scaffolding.blob._UploadObjectRequest;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.util.Check;

@Singleton
public class FileUploadEndpoint {

  private static final int PATH_START = "/upload/".length();
  private static final String BAD_CONTENT_TYPE = "bad-content-type";
  private static final String FILE_TOO_LARGE = "file-too-large";

  private final BlobStoreConnector blobStoreConnector;
  private final BlobConfig blobConfig;

  @Inject
    /* default */ FileUploadEndpoint(
      BlobStoreConnectorFactory blobStoreConnectorFactory,
      BlobStoreConfig config,
      BlobConfig blobConfig
  ) {
    super();
    this.blobStoreConnector = blobStoreConnectorFactory.connector(config);
    this.blobConfig = blobConfig;
  }

  public void uploadRequest(Context context) {
    final var request = context.bodyAsClass(UploadMetadataRequest.class);
    final var path = context.path().substring(PATH_START);
    final var config = blobConfig.child(path);
    final var contentType = request.contentType();
    final var length = request.contentLength();
    Check.that(MediaType.parse(contentType).is(config.mediaType()))
        .otherwise(() -> UserMessage.of(
            BAD_CONTENT_TYPE,
            "The upload request with content-type '{}' doesn't match the expected content-type: {}",
            contentType,
            config.mediaType()
        ));
    Check.that(length <= config.maxLengthInBytes())
        .otherwise(() -> UserMessage.of(
            FILE_TOO_LARGE,
            "The upload request file size ({}) is greater than the maximum allowed size ({})",
            length,
            config.maxLength()
        ));
    final var response = blobStoreConnector.prepareUpload(_UploadObjectRequest.builder()
                                                              .path(path)
                                                              .contentType(contentType)
                                                              .contentLength(length)
                                                              .contentMd5(request.contentMd5())
                                                              .build());
    context.json(_RestResponse.builder()
                     .status(ApiStatus.success)
                     .data(new UploadResponse(path, response.method(), response.url()))
                     .build());
  }

  @Model
      /* default */ interface UploadMetadataRequest {

    @Nonnull
    String contentType();

    long contentLength();

    @Nonnull
    @Property(name = "contentMD5")
    String contentMd5();

  }

  private record UploadResponse(String id, HttpMethod method, URL url) {}

}
