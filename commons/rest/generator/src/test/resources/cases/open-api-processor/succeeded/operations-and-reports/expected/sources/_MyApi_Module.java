package dev.apres.scaffolding.rest.generator.test;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;
import javax.annotation.processing.Generated;

@Generated({
    "dev.apres.scaffolding.rest.generator.test.MyApi",
    "dev.apres.scaffolding.rest.generator.OpenApiProcessor"
})
@Module
interface _MyApi_Module {
  @Provides
  @IntoSet
  static Endpoint provideListMyDataEndpoint(_MyApi_Endpoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/my-data").handler(endpoint::listMyData);
  }
  @Provides
  @IntoSet
  static Endpoint provideSearchMyDataEndpoint(_MyApi_Endpoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/my-data").handler(endpoint::searchMyData);
  }
  @Provides
  @IntoSet
  static Endpoint provideGetMyDataEndpoint(_MyApi_Endpoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/my-data/{myId}").handler(endpoint::getMyData);
  }
  @Provides
  @IntoSet
  static Endpoint provideReportEndpoint(_MyApi_Endpoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/reports/{reportId}")
        .handler(ctx -> endpoint.report(ctx, "reportId"));
  }
}
