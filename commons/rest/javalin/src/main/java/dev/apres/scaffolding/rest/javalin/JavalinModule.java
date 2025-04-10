package dev.apres.scaffolding.rest.javalin;

import java.util.Set;
import java.util.function.Consumer;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.rest.RestConfig;
import dev.apres.scaffolding.rest.RestModule;
import dev.apres.scaffolding.rest.RestServer;
import dev.apres.scaffolding.rest.javalin.admin.AdminModule;
import dev.apres.scaffolding.rest.javalin.auth.JavalinAuthModule;
import dev.apres.scaffolding.rest.javalin.error.JavalinExceptionModule;
import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule;
import dev.apres.scaffolding.rest.javalin.serde.JavalinSerdeModule;
import dev.apres.scaffolding.unit.ByteUnit;

@Module(
    includes = {
        RestModule.class,
        AdminModule.class,
        JavalinSerdeModule.class,
        JavalinExceptionModule.class,
        JavalinObservabilityModule.class,
        JavalinAuthModule.class
    }
)
public interface JavalinModule {

  @Binds
  RestServer bindJavalinRestServer(JavalinRestServer restServer);

  @Multibinds
  Set<Consumer<JavalinConfig>> multiBindJavalinConfigConsumers();

  @Multibinds
  Set<Endpoint> multiBindEndpoints();

  @Multibinds
  Set<OrderedHandler> multiBindHandlers();

  @Multibinds
  Set<Consumer<Javalin>> multiBindJavalinAppConsumers();

  @Provides
  @IntoSet
  static Consumer<JavalinConfig> provideMaxRequestLengthConfig(RestConfig config) {
    return cfg -> cfg.http.maxRequestSize = config.maxRequestLength().convertTo(ByteUnit.BYTE).longValue();
  }

}
