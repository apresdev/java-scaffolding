package dev.apres.scaffolding.rest.generator.test;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.test.MyApi", "dev.apres.scaffolding.rest.generator.OpenApiProcessor" })
@Module
interface _MyApi_Module {
  @Provides
  @IntoSet
  static Endpoint provideListWidgetsEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/parents/{parentId}/widgets").handler(endpoint::listWidgets);
  }
}
