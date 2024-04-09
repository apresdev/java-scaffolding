package dev.apres.scaffolding.app.bootstrap;

import dagger.Binds;
import dagger.Module;

@Module
public interface SystemShutdownModule {

  @Binds
  Shutdown bindSystemShutdown(SystemShutdown shutdown);

}
