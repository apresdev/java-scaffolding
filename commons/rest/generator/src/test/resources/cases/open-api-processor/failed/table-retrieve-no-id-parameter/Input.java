package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;

@OpenApi(
    spec = "src/test/resources/cases/open-api-processor/failed/table-retrieve-no-id-parameter/openapi.json",
    queries = "test-operations.yaml",
    sources = {
        @OpenApi.Source(
            implementation = OpenApi.Implementation.TABLE,
            db = "oltp",
            operations = {
                @OpenApi.Operation(value = "retrieveWidget", action = Action.RETRIEVE, entity = "Widget")
            }
        )
    }
)
interface MyApi {}
