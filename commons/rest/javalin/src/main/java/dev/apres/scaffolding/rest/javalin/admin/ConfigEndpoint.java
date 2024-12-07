package dev.apres.scaffolding.rest.javalin.admin;

import java.util.Optional;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.Context;

import dev.apres.scaffolding.config.manager.ConfigManager;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.util.Classes;

@Singleton
/* default */ class ConfigEndpoint {

  private final ConfigManager configManager;

  @Inject
  /* default */ ConfigEndpoint(@Nonnull final ConfigManager configManager) {
    super();
    this.configManager = configManager;
  }

  /* default */ void get(Context context) {
    context.json(configManager.config());
  }

  @SuppressWarnings("PMD.LinguisticNaming")
  /* default */ void getProperty(Context context) {
    String property = context.pathParam(AdminModule.CONFIG_PROPERTY);
    context.json(configManager.config().get(property));
  }

  /* default */ void update(Context context) {
    String property = context.pathParam(AdminModule.CONFIG_PROPERTY);
    Class<?> type = Optional.ofNullable(context.queryParam("type"))
        .flatMap(Classes::loadIfPresent)
        .orElse(Object.class);
    configManager.update(new Property(property), context.bodyAsClass(type));
  }

}
