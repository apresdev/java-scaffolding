package dev.apres.scaffolding.serde.jackson.config;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.cfg.MapperBuilder;

@Singleton
/* default */ class EnumConfigurator implements JacksonConfigurator {

  @Inject
  /* default */ EnumConfigurator() {
    super();
  }

  @Override
  @Nonnull
  public MapperBuilder<?, ?> configure(@Nonnull MapperBuilder<?, ?> builder) {
    return builder.enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS);
  }

}
