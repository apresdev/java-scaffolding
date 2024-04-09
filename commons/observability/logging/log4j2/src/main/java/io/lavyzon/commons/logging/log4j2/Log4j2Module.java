package io.lavyzon.commons.logging.log4j2;

import dagger.Binds;
import dagger.Module;

import io.lavyzon.commons.logging.LogConfigurator;

@Module
public interface Log4j2Module {

  @Binds
  LogConfigurator bindLog4j2Configurator(Log4j2Configurator configurator);

}
