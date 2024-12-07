package dev.apres.scaffolding.blob.s3.commands;

import javax.annotation.Nonnull;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

import dev.apres.scaffolding.blob.s3.S3Config;
import dev.apres.scaffolding.util.Check;

/**
 * The DeleteObjectCommand is used to delete an object in an S3 bucket.
 */
public class DeleteObjectCommand extends S3ClientCommand<Void> {

  /**
   * The S3 Connector configuration, used to look up the bucket.
   */
  @Nonnull
  private final S3Config config;

  /**
   * The path to the object to delete.
   */
  @Nonnull
  private final String path;

  /**
   * Creates an instance of a DeleteObjectCommand.
   *
   * @param client The S3 client.
   * @param config The S3 Connector configuration, used to lookup the bucket.
   * @param path The path to the object to delete.
   */
  public DeleteObjectCommand(
      @Nonnull final S3Client client,
      @Nonnull final S3Config config,
      @Nonnull final String path
  ) {
    super(client);
    Check.notNull(config, "config");
    Check.notEmpty(path, "path");

    this.config = config;
    this.path = path;
  }

  @Override
  public Void invoke() {
    // TODO: Determine how to handle MFA if MFA-delete is enabled on objects.
    final var builder = DeleteObjectRequest.builder()
        .bucket(this.config.bucket())
        .key(this.path);

    this.receiver.deleteObject(builder.build());

    return null;
  }

}
