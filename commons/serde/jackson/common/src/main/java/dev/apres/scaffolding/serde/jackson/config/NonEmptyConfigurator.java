package dev.apres.scaffolding.serde.jackson.config;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;

@Singleton
/* default */ class NonEmptyConfigurator implements JacksonConfigurator {

  @Inject
  /* default */ NonEmptyConfigurator() {
    super();
  }

  @Override
  @Nonnull
  public ObjectMapper configure(@Nonnull ObjectMapper mapper) {
    return mapper.setDefaultPropertyInclusion(Include.NON_EMPTY);
  }

}
