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
  static Endpoint provideListReadOnlyEntitiesEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/read-only-entities").handler(endpoint::listReadOnlyEntities);
  }

  @Provides
  @IntoSet
  static Endpoint provideListGlobalEntitiesEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/global-entities").handler(endpoint::listGlobalEntities);
  }

  @Provides
  @IntoSet
  static Endpoint provideCreateGlobalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/global-entities").handler(endpoint::createGlobalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideRetrieveGlobalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/global-entities/{globalEntityId}").handler(endpoint::retrieveGlobalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideUpdateGlobalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.PUT, "/global-entities/{globalEntityId}").handler(endpoint::updateGlobalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideDeleteGlobalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.DELETE, "/global-entities/{globalEntityId}").handler(endpoint::deleteGlobalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideListTenantEntitiesEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/tenant-entities").handler(endpoint::listTenantEntities);
  }

  @Provides
  @IntoSet
  static Endpoint provideCreateTenantEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/tenant-entities").handler(endpoint::createTenantEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideRetrieveTenantEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/tenant-entities/{tenantEntityId}").handler(endpoint::retrieveTenantEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideUpdateTenantEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.PUT, "/tenant-entities/{tenantEntityId}").handler(endpoint::updateTenantEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideDeleteTenantEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.DELETE, "/tenant-entities/{tenantEntityId}").handler(endpoint::deleteTenantEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideListNaturalEntitiesEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/natural-entities").handler(endpoint::listNaturalEntities);
  }

  @Provides
  @IntoSet
  static Endpoint provideCreateNaturalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/natural-entities/{naturalEntityId}").handler(endpoint::createNaturalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideRetrieveNaturalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/natural-entities/{naturalEntityId}").handler(endpoint::retrieveNaturalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideUpdateNaturalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.PUT, "/natural-entities/{naturalEntityId}").handler(endpoint::updateNaturalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideDeleteNaturalEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.DELETE, "/natural-entities/{naturalEntityId}").handler(endpoint::deleteNaturalEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideListUserEntitiesEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/collection/{collectionId}/user-entities").handler(endpoint::listUserEntities);
  }

  @Provides
  @IntoSet
  static Endpoint provideCreateUserEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.POST, "/collection/{collectionId}/user-entities").handler(endpoint::createUserEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideRetrieveUserEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/collection/{collectionId}/user-entities/{userEntityId}").handler(endpoint::retrieveUserEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideUpdateUserEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.PUT, "/collection/{collectionId}/user-entities/{userEntityId}").handler(endpoint::updateUserEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideDeleteUserEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.DELETE, "/collection/{collectionId}/user-entities/{userEntityId}").handler(endpoint::deleteUserEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideRetrieveSingletonEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.GET, "/collection/{collectionId}/global-entities/{globalEntityId}/singleton-entity").handler(endpoint::retrieveSingletonEntity);
  }

  @Provides
  @IntoSet
  static Endpoint provideUpsertSingletonEntityEndpoint(_MyApi_Oltp_0_EndPoint endpoint) {
    return new Endpoint.Companion.EndpointBuilder(HandlerType.PUT, "/collection/{collectionId}/global-entities/{globalEntityId}/singleton-entity").handler(endpoint::upsertSingletonEntity);
  }
}
