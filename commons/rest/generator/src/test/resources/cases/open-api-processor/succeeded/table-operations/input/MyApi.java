package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.test.OpenApiTest;

@OpenApi(
    spec = "src/test/resources/test-spec.json",
    queries = "test-operations.yaml",
    sources = {
        @OpenApi.Source(
            implementation = OpenApi.Implementation.TABLE,
            db = "oltp",
            operations = {
                @OpenApi.Operation(value = "listReadOnlyEntities", action = Action.LIST, entity = "ReadOnlyEntity"),
                @OpenApi.Operation(value = "listGlobalEntities", action = Action.LIST, entity = "GlobalEntity"),
                @OpenApi.Operation(value = "createGlobalEntity", action = Action.CREATE, entity = "GlobalEntity"),
                @OpenApi.Operation(value = "retrieveGlobalEntity", action = Action.RETRIEVE, entity = "GlobalEntity"),
                @OpenApi.Operation(value = "updateGlobalEntity", action = Action.UPDATE, entity = "GlobalEntity"),
                @OpenApi.Operation(value = "deleteGlobalEntity", action = Action.DELETE, entity = "GlobalEntity"),
                @OpenApi.Operation(value = "listTenantEntities", action = Action.LIST, entity = "TenantEntity"),
                @OpenApi.Operation(value = "createTenantEntity", action = Action.CREATE, entity = "TenantEntity"),
                @OpenApi.Operation(value = "retrieveTenantEntity", action = Action.RETRIEVE, entity = "TenantEntity"),
                @OpenApi.Operation(value = "updateTenantEntity", action = Action.UPDATE, entity = "TenantEntity"),
                @OpenApi.Operation(value = "deleteTenantEntity", action = Action.DELETE, entity = "TenantEntity"),
                @OpenApi.Operation(value = "listNaturalEntities", action = Action.LIST, entity = "NaturalEntity"),
                @OpenApi.Operation(value = "createNaturalEntity", action = Action.CREATE, entity = "NaturalEntity"),
                @OpenApi.Operation(value = "retrieveNaturalEntity", action = Action.RETRIEVE, entity = "NaturalEntity"),
                @OpenApi.Operation(value = "updateNaturalEntity", action = Action.UPDATE, entity = "NaturalEntity"),
                @OpenApi.Operation(value = "deleteNaturalEntity", action = Action.DELETE, entity = "NaturalEntity"),
                @OpenApi.Operation(value = "listUserEntities", action = Action.LIST, entity = "UserEntity"),
                @OpenApi.Operation(value = "createUserEntity", action = Action.CREATE, entity = "UserEntity"),
                @OpenApi.Operation(value = "retrieveUserEntity", action = Action.RETRIEVE, entity = "UserEntity"),
                @OpenApi.Operation(value = "updateUserEntity", action = Action.UPDATE, entity = "UserEntity"),
                @OpenApi.Operation(value = "deleteUserEntity", action = Action.DELETE, entity = "UserEntity"),
                @OpenApi.Operation(value = "retrieveSingletonEntity", action = Action.RETRIEVE, entity = "SingletonEntity"),
                @OpenApi.Operation(value = "upsertSingletonEntity", action = Action.UPSERT, entity = "SingletonEntity")
            }
        ),
        @OpenApi.Source(
            implementation = OpenApi.Implementation.JDBC,
            db = "olap",
            operations = {}
        )
    }
)
interface MyApi {}
