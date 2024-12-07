package dev.apres.scaffolding.blob.s3;

import java.time.Duration;
import javax.annotation.Nonnull;

import org.immutables.value.Value;

import dev.apres.scaffolding.blob.BlobStoreConfig;
import dev.apres.scaffolding.cloud.aws.AwsConfig;
import dev.apres.scaffolding.model.annotation.Model;

@Model(typeIdentifier = "s3")
public interface S3Config extends BlobStoreConfig, AwsConfig {

  @Model.Property(description = "The name of the S# bucket.")
  @Nonnull
  String bucket();

  @Model.Property(description = "The duration for which pre-signed S# requests will be valid.  Defaults to 30 minutes.")
  @Nonnull
  default Duration preSignDuration() {
    return Duration.ofMinutes(30);
  }

  @Value.Check
  default void validateBucketName() {
    S3Restrictions.bucketName(bucket());
  }

}
