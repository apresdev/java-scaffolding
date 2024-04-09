package dev.apres.commons.serde.jackson.converter;

import dagger.Binds;
import dagger.Module;

import dev.apres.commons.serde.Converter;

@Module
public interface JacksonConverterModule {

  @Binds
  Converter bindJacksonConverter(JacksonConverter converter);

}
