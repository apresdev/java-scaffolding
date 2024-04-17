package dev.apres.scaffolding.rest.javalin;

import java.util.Set;
import java.util.function.Consumer;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;
import io.javalin.config.JavalinConfig;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.rest.RestModule;
import dev.apres.scaffolding.rest.RestServer;
import dev.apres.scaffolding.rest.javalin.admin.AdminModule;
import dev.apres.scaffolding.rest.javalin.serde.JavalinSerdeModule;

@Module(
    includes = {
        RestModule.class,
        AdminModule.class,
        JavalinSerdeModule.class
    }
)
public interface JavalinModule {

  @Binds
  RestServer bindJavalinRestServer(JavalinRestServer restServer);

  @Multibinds
  Set<Consumer<JavalinConfig>> multiBindRestConfigConsumers();

  @Multibinds
  Set<Endpoint> multiBindEndpoints();

}
