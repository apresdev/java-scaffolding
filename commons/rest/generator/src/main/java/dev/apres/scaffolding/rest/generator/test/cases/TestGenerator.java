package dev.apres.scaffolding.rest.generator.test.cases;

import javax.annotation.Nonnull;

import com.squareup.javapoet.MethodSpec;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;

public interface TestGenerator {

  Action action();

  MethodSpec generate(
      @Nonnull TestGeneratorContext context,
      @Nonnull String entity,
      @Nonnull PathOperation operation
  );

}
