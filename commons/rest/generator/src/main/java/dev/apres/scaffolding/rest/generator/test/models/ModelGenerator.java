package dev.apres.scaffolding.rest.generator.test.models;

import javax.annotation.Nonnull;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;

public interface ModelGenerator {

  @SuppressWarnings("rawtypes")
  void generateModelGenerator(
      @Nonnull ProcessorContext context,
      @Nonnull ClassName className,
      @Nonnull Schema schema
  );

  @SuppressWarnings("rawtypes")
  @Nonnull
  CodeBlock generateValue(
      @Nonnull ProcessorContext context,
      @Nonnull String property,
      @Nonnull ClassName className,
      @Nonnull Schema schema
  );

}
