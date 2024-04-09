package io.lavyzon.commons.serde.jackson.converter;

import dagger.Binds;
import dagger.Module;

import io.lavyzon.commons.serde.Converter;

@Module
public interface JacksonConverterModule {

  @Binds
  Converter bindJacksonConverter(JacksonConverter converter);

}
