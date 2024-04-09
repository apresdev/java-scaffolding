package dev.apres.scaffolding.lifecycle;

import dagger.Binds;
import dagger.Module;

@Module
public interface TerminatorModule {

  @Binds
  Terminator bindsTerminator(ToppologicalSortTerminator terminator);

}
