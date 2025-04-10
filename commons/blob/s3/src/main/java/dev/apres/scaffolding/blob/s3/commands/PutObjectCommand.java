package dev.apres.scaffolding.blob.s3.commands;

import javax.annotation.Nonnull;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.ContentStreamProvider;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.util.Check;

/**
 * The PutObjectCommand is used to store an object in an S3 bucket.
 */
public class PutObjectCommand extends S3ClientCommand<Void> {

  /**
   * The S3 Connector configuration, used to look up the bucket.
   */
  @Nonnull
  private final S3Config config;

  /**
   * The path to the object to store.
   */
  @Nonnull
  private final String path;
  /**
   * The content of the object to store.
   */
  @Nonnull
  private final InputStreamSupplier content;
  /**
   * The content type of the object to store.
   */
  @Nonnull
  private final String contentType;

  /**
   * Creates an instance of a PutObjectCommand.
   *
   * @param client The S3 client.
   * @param config The S3 Connector configuration, used to lookup the bucket.
   * @param path The path to the object to store.
   * @param content The content of the object to store
   */
  public PutObjectCommand(
      @Nonnull final S3Client client,
      @Nonnull final S3Config config,
      @Nonnull final String path,
      @Nonnull final InputStreamSupplier content,
      @Nonnull final String contentType
  ) {
    super(client);
    Check.notNull(config, "config");
    Check.notEmpty(path, "path");
    Check.notNull(content, "content");
    Check.notNull(contentType, "content type");

    this.config = config;
    this.path = path;
    this.content = content;
    this.contentType = contentType;
  }

  @Override
  public Void invoke() {
    final var builder = PutObjectRequest.builder()
        .bucket(this.config.bucket())
        .key(this.path);

    this.receiver.putObject(builder.build(), RequestBody.fromContentProvider(ContentStreamProvider.fromInputStream(content.get()), contentType));

    return null;
  }

}
