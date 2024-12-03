package dev.apres.scaffolding.blob.s3.commands;

import java.time.ZonedDateTime;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;

import dev.apres.scaffolding.blob.ObjectMetadata;
import dev.apres.scaffolding.blob._ObjectMetadata;
import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.util.Check;

public class ListObjectsCommand extends S3ClientCommand<Stream<ObjectMetadata>> {

  @Nonnull
  private final S3Config config;

  @Nonnull
  private final String path;

  @Nullable
  private final String after;

  public ListObjectsCommand(
      @Nonnull final S3Client client, @Nonnull final S3Config config,
      @Nonnull final String path,
      @Nullable final String after
  ) {
    super(client);

    Check.notNull(config, "config");
    Check.notNull(client, "client");
    Check.notNull(path, "path");

    this.config = config;
    this.path = path;
    this.after = after;
  }

  @Override
  public Stream<ObjectMetadata> invoke() {

    final var builder = ListObjectsV2Request.builder()
        .bucket(this.config.bucket())
        .prefix(this.path);

    if (this.after != null) {
      builder.startAfter(this.after);
    }

    return this.receiver.listObjectsV2Paginator(builder.build())
        .stream()
        .flatMap(r -> r.contents().stream())
        .map(content -> _ObjectMetadata.builder()
            .path(content.key())
            .etag(content.eTag())
            .size(content.size())
            .lastModified(ZonedDateTime.ofInstant(content.lastModified(), Dates.DEFAULT_TIME_ZONE))
            .build()
        );

  }

}
