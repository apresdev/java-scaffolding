package dev.apres.scaffolding.rest.generator.test.cases;

import javax.annotation.Nonnull;

import com.google.common.collect.Multimap;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rest.generator.OpenApi.Operation;

@SuppressWarnings("NullableProblems")
@Model
public interface TestGeneratorContext {

  /**
   * The annotation processor context.
   *
   * @return the annotation processor context.
   */
  @Nonnull
  ProcessorContext processorContext();

  /**
   * The current package name.
   *
   * @return the current package name.
   */
  @Nonnull
  String packageName();

  /**
   * The name of the class that was annotated with the {@link dev.apres.scaffolding.rest.generator.test.OpenApiTest} annotation.
   *
   * @return the name of the class that was annotated with the {@link dev.apres.scaffolding.rest.generator.test.OpenApiTest} annotation.
   */
  @Nonnull
  String className();

  /**
   * An index of Entity name to collection of operations for said entity.
   *
   * @return the index of entity name to collection of operations.
   */
  @Nonnull
  Multimap<String, Operation> index();

}
