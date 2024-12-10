package dev.apres.scaffolding.rest.javalin.blob;

import java.net.URL;
import java.util.Map.Entry;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.net.MediaType;
import com.google.re2j.Pattern;
import io.javalin.http.Context;

import dev.apres.scaffolding.blob.BlobStoreConfig;
import dev.apres.scaffolding.blob.BlobStoreConnector;
import dev.apres.scaffolding.blob.BlobStoreConnectorFactory;
import dev.apres.scaffolding.blob._UploadObjectRequest;
import dev.apres.scaffolding.exception.InvalidArgumentException;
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
  private static final String INVALID_MD5 = "invalid-md5";
  private static final Pattern MD5_PATTERN = Pattern.compile("[a-zA-Z0-9+/=]{24}");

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
    final var config = findConfig(blobConfig, path);

    final var contentType = request.contentType();
    checkContentType(MediaType.parse(contentType), config.mediaTypes());

    final var length = request.contentLength();
    Check.that(length <= config.maxLengthInBytes())
        .otherwise(() -> UserMessage.of(
            FILE_TOO_LARGE,
            "The upload request file size ({}) is greater than the maximum allowed size ({})",
            length,
            config.maxLength()
        ));

    final var md5 = request.contentMd5();
    Check.that(MD5_PATTERN.matches(md5))
        .otherwise(() -> UserMessage.of(
            INVALID_MD5,
            "The provided MD5 is not a valid MD5 hash: {}",
            md5
        ));
    final var fullPath = config.normalizedPrefix() + path;
    final var response = blobStoreConnector.prepareUpload(_UploadObjectRequest.builder()
                                                              .path(fullPath)
                                                              .contentType(contentType)
                                                              .contentLength(length)
                                                              .contentMd5(md5)
                                                              .build());
    context.json(_RestResponse.builder()
                     .status(ApiStatus.success)
                     .data(new UploadResponse(fullPath, response.method(), response.url()))
                     .build());
  }

  private boolean checkContentType(MediaType contentType, Set<MediaType> allowed) {
    for (MediaType mediaType : allowed) {
      if (contentType.is(mediaType)) {
        return true;
      }
    }
    throw new InvalidArgumentException(UserMessage.of(
        BAD_CONTENT_TYPE,
        "The upload request with content-type '{}' doesn't match one of the expected content-types: {}",
        contentType,
        allowed
    ));
  }

  private BlobConfig findConfig(BlobConfig config, String path) {
    for (Entry<Pattern, BlobConfig> entry : config.patternChildren().entrySet()) {
      if (entry.getKey().matches(path)) {
        return entry.getValue();
      }
    }
    return config;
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
