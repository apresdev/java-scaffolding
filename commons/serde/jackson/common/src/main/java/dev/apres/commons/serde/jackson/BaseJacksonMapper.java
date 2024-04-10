package dev.apres.scaffolding.serde.jackson;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.MapperBuilder;

import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;

/**
 * Base class for an implementation based on Jackson's {@link com.fasterxml.jackson.databind.ObjectMapper}.
 */
public abstract class BaseJacksonMapper extends LogAwareSingleton {

  private final ObjectMapper mapper;

  protected BaseJacksonMapper(@Nonnull MapperBuilder<?, ?> builder, @Nonnull Iterable<? extends JacksonConfigurator> configurators) {
    super();
    this.mapper = configure(builder, configurators);
  }

  protected ObjectMapper mapper() {
    return mapper;
  }

  // static so that it can safely be invoked from the constructor
  private static ObjectMapper configure(MapperBuilder<?, ?> builder, Iterable<? extends JacksonConfigurator> configurators) {
    MapperBuilder<?, ?> configured = builder;
    for (JacksonConfigurator configurator : configurators) {
      configured = configurator.configure(configured);
    }
    ObjectMapper mapper = configured.build();
    for (JacksonConfigurator configurator : configurators) {
      configurator.configure(mapper);
    }
    return mapper;
  }

}
