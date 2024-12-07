package dev.apres.scaffolding.rest.generator.openapi;

import java.io.File;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import io.swagger.v3.oas.models.OpenAPI;

public interface OpenApiProvider extends Supplier<OpenAPI> {

  void configure(@Nonnull File file);

  void configure(@Nonnull OpenAPI specification);

}
