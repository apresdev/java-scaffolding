package dev.apres.scaffolding.rest.generator.openapi;

import java.io.File;
import javax.annotation.Nonnull;

import io.swagger.v3.oas.models.OpenAPI;

public interface OpenApiParser {

  OpenAPI parse(@Nonnull File file);

}
