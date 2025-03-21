package dev.apres.scaffolding.rest.javalin.observability;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.Context;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.manager.ConfigManagerModule.Config;
import dev.apres.scaffolding.version.Version;

@Singleton
/* default */ class HeaderFilter {

  private static final String PREFIX = "x-apres-";
  private static final String VERSION = PREFIX + "version";
  private static final String SERVER = PREFIX + "server";
  /* default */ static final String TIME = PREFIX + "time";

  private final String server;
  private final String version;

  @Inject
  /* default */ HeaderFilter(AppConfig config, @Config Version version) {
    super();
    this.server = config.identifier();
    this.version = version.toString();
  }

  /* default */ void handle(Context context) {
    context.header(VERSION, version);
    context.header(SERVER, server);
  }

}
