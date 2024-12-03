package dev.apres.scaffolding.blob.s3.commands;

import javax.annotation.Nonnull;

import software.amazon.awssdk.services.s3.S3Client;

import dev.apres.scaffolding.patterns.command.BaseCommand;

/* default */ abstract class S3ClientCommand<T> extends BaseCommand<T, S3Client> {

  protected S3ClientCommand(@Nonnull final S3Client receiver) {
    super(receiver);
  }

}
