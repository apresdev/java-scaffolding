package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;

@OpenApi(
    spec = "src/test/resources/cases/open-api-processor/failed/table-id-without-reference/openapi.json",
    queries = "test-operations.yaml",
    sources = {
        @OpenApi.Source(
            implementation = OpenApi.Implementation.TABLE,
            db = "oltp",
            operations = {
                @OpenApi.Operation(value = "listWidgets", action = Action.LIST, entity = "Widget")
            }
        )
    }
)
interface MyApi {}
