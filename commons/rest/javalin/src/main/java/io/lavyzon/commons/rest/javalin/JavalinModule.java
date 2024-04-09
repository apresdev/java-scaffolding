package io.lavyzon.commons.rest.javalin;

import java.util.Set;
import java.util.function.Consumer;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;
import io.javalin.config.JavalinConfig;
import io.javalin.router.Endpoint;

import io.lavyzon.commons.rest.RestModule;
import io.lavyzon.commons.rest.RestServer;
import io.lavyzon.commons.rest.javalin.admin.AdminModule;

@Module(
    includes = {
        RestModule.class,
        AdminModule.class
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
