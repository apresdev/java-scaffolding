package dev.apres.scaffolding.rest.generator.test.cases;

import javax.annotation.Nonnull;

public interface IntegrationTestGenerator {

  void generate(
      @Nonnull TestGeneratorContext context
  );

}
