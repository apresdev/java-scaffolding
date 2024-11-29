package dev.apres.scaffolding.blob.s3.commands;

import javax.annotation.Nonnull;

import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import dev.apres.scaffolding.patterns.command.BaseCommand;

/* default */ abstract class S3PresignerCommand<T> extends BaseCommand<T, S3Presigner> {

  protected S3PresignerCommand(@Nonnull final S3Presigner receiver) {
    super(receiver);
  }

}
