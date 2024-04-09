package io.lavyzon.commons.rest;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

import io.lavyzon.commons.lifecycle.Initializable;

@Module
public interface RestModule {

  @Binds
  @IntoSet
  Initializable bindRestServer(RestServer restServer);

}
