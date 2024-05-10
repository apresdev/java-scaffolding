package dev.apres.scaffolding.rest.generator.openapi;

import javax.annotation.Nonnull;
import javax.inject.Qualifier;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

@Module
public interface OpenApiModule {

  @Provides
  @Singleton
  @FullyResolved
  static OpenApiParser provideFullyResolvedParser() {
    return file -> {
      final var options = new ParseOptions();
      options.setResolve(true);
      options.setResolveFully(true);

      final var parser = new OpenAPIV3Parser();
      final var openApi = parser.read(file.getAbsolutePath(), null, options);

      Check.that(openApi != null)
          .otherwise(() -> SimpleMessage.of("failed to parse specification file {}", file.getAbsolutePath()));

      return openApi;
    };
  }

  @Provides
  @Singleton
  @Unresolved
  static OpenApiParser provideUnresolvedParser() {
    return file -> {
      final var options = new ParseOptions();
      options.setResolve(false);
      options.setResolveFully(false);

      final var parser = new OpenAPIV3Parser();
      final var openApi = parser.read(file.getAbsolutePath(), null, options);

      Check.that(openApi != null)
          .otherwise(() -> SimpleMessage.of("failed to parse specification file {}", file.getAbsolutePath()));

      return openApi;

    };
  }

  @Provides
  @Singleton
  @FullyResolved
  static OpenApiProvider provideFullyResolvedOpenApiProvider(
      @FullyResolved @Nonnull final OpenApiParser parser
  ) {
    return new OpenApiProviderParser(parser);
  }

  @Provides
  @Singleton
  @Unresolved
  static OpenApiProvider provideUnresolvedOpenApiProvider(
      @Unresolved @Nonnull final OpenApiParser parser
  ) {
    return new OpenApiProviderParser(parser);
  }

  @Qualifier
  @interface FullyResolved {}

  @Qualifier
  @interface Unresolved {}

}
