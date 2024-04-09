package dev.apres.scaffolding.serde.jackson.config;

import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.cfg.MapperBuilder;

@Singleton
/* default */ class ModuleConfigurator implements JacksonConfigurator {

  private final Set<Module> modules;

  @Inject
  /* default */ ModuleConfigurator(Set<Module> modules) {
    super();
    this.modules = modules;
  }

  @Override
  @Nonnull
  public MapperBuilder<?, ?> configure(@Nonnull MapperBuilder<?, ?> builder) {
    MapperBuilder<?, ?> withModules = builder;
    for (Module module : modules) {
      withModules = withModules.addModule(module);
    }
    return withModules;
  }

}
