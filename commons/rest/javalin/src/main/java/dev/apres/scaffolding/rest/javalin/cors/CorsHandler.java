package dev.apres.scaffolding.rest.javalin.cors;

import java.util.List;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.config.JavalinConfig;
import io.javalin.plugin.bundled.CorsPluginConfig.CorsRule;

import dev.apres.scaffolding.rest.RestConfig.RestCorsConfig;

@Singleton
/* default */ class CorsHandler implements Consumer<JavalinConfig> {

  private static final String[] EMPTY_STRINGS = {};
  private static final String ANY_HOST = "*";

  private final RestCorsConfig config;

  @Inject
  /* default */ CorsHandler(RestCorsConfig config) {
    super();
    this.config = config;
  }

  @Override
  public void accept(JavalinConfig cfg) {
    cfg.bundledPlugins.enableCors(cors -> cors.addRule(rule -> configure(rule, config.hosts())));
  }

  private void configure(CorsRule rule, List<String> hosts) {
    rule.defaultScheme = "https";
    if (hosts.isEmpty() || ANY_HOST.equals(hosts.get(0))) {
      rule.reflectClientOrigin = true;
    } else {
      String host = hosts.get(0);
      String[] others;
      if (hosts.size() == 1) {
        others = EMPTY_STRINGS;
      } else {
        others = hosts.subList(1, hosts.size()).toArray(EMPTY_STRINGS);
      }
      rule.allowHost(host, others);
    }
  }

}
