package dev.apres.scaffolding.concurrent;

import dagger.Binds;
import dagger.Module;

@Module
public interface ThreadDumpModule {

  @Binds
  ThreadDump bindThreadDump(MxBeanThreadDump threadDump);

}
