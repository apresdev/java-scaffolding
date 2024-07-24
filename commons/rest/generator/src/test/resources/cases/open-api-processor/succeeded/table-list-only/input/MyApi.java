package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.test.OpenApiTest;

@OpenApi(
    spec = "src/test/resources/cases/open-api-processor/succeeded/table-list-only/openapi.json",
    queries = "test-operations.yaml",
    sources = {
        @OpenApi.Source(
            implementation = OpenApi.Implementation.TABLE,
            db = "oltp",
            operations = {
                @OpenApi.Operation(value = "listWidgets", action = Action.LIST, entity = "Widget"),
            }
        )
    }
)
interface MyApi {}
