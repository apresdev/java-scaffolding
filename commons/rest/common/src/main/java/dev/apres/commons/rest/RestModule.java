package dev.apres.commons.rest;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

import dev.apres.commons.lifecycle.Initializable;

@Module
public interface RestModule {

  @Binds
  @IntoSet
  Initializable bindRestServer(RestServer restServer);

}
