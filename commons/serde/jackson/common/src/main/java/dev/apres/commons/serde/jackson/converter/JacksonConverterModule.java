package dev.apres.scaffolding.serde.jackson.converter;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.serde.Converter;

@Module
public interface JacksonConverterModule {

  @Binds
  Converter bindJacksonConverter(JacksonConverter converter);

}
