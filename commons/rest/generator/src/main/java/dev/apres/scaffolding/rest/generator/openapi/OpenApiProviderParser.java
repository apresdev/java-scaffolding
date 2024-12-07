package dev.apres.scaffolding.rest.generator.openapi;

import java.io.File;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import io.swagger.v3.oas.models.OpenAPI;

import dev.apres.scaffolding.message.Messages;

/* default */ class OpenApiProviderParser implements OpenApiProvider {

  @Nonnull
  private final OpenApiParser parser;

  private OpenAPI openApi;

  @Inject
    /* default */ OpenApiProviderParser(@Nonnull final OpenApiParser parser) {
    this.parser = parser;
  }

  /**
   * Configure the provider to supply an {@link OpenAPI} by parsing the contents from the given {@link File}.
   *
   * @param file the file indicating the location of the contents to parse.
   */
  @Override
  public void configure(@Nonnull final File file) {
    this.configure(parser.parse(file));
  }

  @Override
  public void configure(@Nonnull final OpenAPI openApi) {
    this.openApi = openApi;
  }

  @Override
  public OpenAPI get() {
    if (openApi == null) {
      throw new IllegalStateException(
          Messages.format("{} has not been configured.", OpenApiProviderParser.class.getSimpleName())
      );
    }

    // TODO: In the future it might be best to make a copy of this, or find an immutable version of the OpenAPI specification.
    return openApi;
  }

}
