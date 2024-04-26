package dev.apres.scaffolding.monitoring;

import javax.annotation.Nonnull;

public interface MetricExporter {

  @Nonnull
  String contentType();

  @Nonnull
  byte[] metrics();

}
