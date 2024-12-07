package dev.apres.scaffolding.rest.generator.source.table;

import javax.annotation.Nonnull;

import com.squareup.javapoet.MethodSpec;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;

public interface OperationGenerator {

  Action action();

  MethodSpec generate(
      @Nonnull OperationGeneratorContext context,
      @Nonnull OpenApi.Operation operation
  );

}
