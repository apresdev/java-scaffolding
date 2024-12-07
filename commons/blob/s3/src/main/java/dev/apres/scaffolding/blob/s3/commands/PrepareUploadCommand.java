package dev.apres.scaffolding.blob.s3.commands;

import javax.annotation.Nonnull;

import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import dev.apres.scaffolding.blob.PreparedUploadEndpoint;
import dev.apres.scaffolding.blob.UploadObjectRequest;
import dev.apres.scaffolding.blob._PreparedUploadEndpoint;
import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;

public class PrepareUploadCommand extends S3PresignerCommand<PreparedUploadEndpoint> {

  @Nonnull
  private final S3Config config;

  @Nonnull
  private final UploadObjectRequest request;

  public PrepareUploadCommand(
      @Nonnull final S3Presigner preSigner,
      @Nonnull final S3Config config,
      @Nonnull final UploadObjectRequest request
  ) {

    super(preSigner);

    Check.notNull(config, "config");
    Check.notNull(request, "request");

    this.config = config;
    this.request = request;
  }

  @Override
  public PreparedUploadEndpoint invoke() {

    final var contentEncoding = Default.as(request.contentEncoding(), "");

    final var putObjectRequest = PutObjectRequest.builder()
        .bucket(config.bucket())
        .key(request.path())
        .contentType(request.contentType())
        .contentMD5(request.contentMd5())
        .contentLength(request.contentLength());

    if (!contentEncoding.isEmpty()) {
      putObjectRequest.contentEncoding(contentEncoding);
    }

    final var signedRequest = this.receiver.presignPutObject(
        PutObjectPresignRequest.builder()
            .putObjectRequest(putObjectRequest.build())
            .signatureDuration(this.config.preSignDuration())
            .build()
    );

    return _PreparedUploadEndpoint.builder()
        .method(HttpMethod.PUT)
        .url(signedRequest.url())
        .build();
  }

}
