package dev.apres.commons.lifecycle;

import dagger.Binds;
import dagger.Module;

@Module
public interface TerminatorModule {

  @Binds
  Terminator bindsTerminator(ToppologicalSortTerminator terminator);

}
