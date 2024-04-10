package dev.apres.scaffolding.rest;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

import dev.apres.scaffolding.lifecycle.Initializable;

@Module
public interface RestModule {

  @Binds
  @IntoSet
  Initializable bindRestServer(RestServer restServer);

}
