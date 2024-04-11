package dev.apres.scaffolding.serde.jackson.config;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.MapperBuilder;

/**
 * Interface to configure a Jackson mapper, either through the {@link MapperBuilder} or directly on the {@link ObjectMapper}.
 */
public interface JacksonConfigurator {

  /**
   * Configures the object mapper through its builder.
   *
   * @param builder the builder
   * @return the builder with the configuration changes
   */
  @Nonnull
  default MapperBuilder<?, ?> configure(@Nonnull MapperBuilder<?, ?> builder) {
    return builder;
  }

  /**
   * Configures the object mapper.
   *
   * @param mapper the mapper
   * @return the mapper with the configuration changes
   */
  @Nonnull
  default ObjectMapper configure(@Nonnull ObjectMapper mapper) {
    return mapper;
  }

}
