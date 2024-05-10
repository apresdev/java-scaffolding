package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.OpenApi;

@OpenApi(
    spec = "src/test/resources/test-spec.json",
    queries = "test-operations.yaml",
    operations = {
        @OpenApi.Operation(value = "listMyData", contentType = "test/plain")
    }
)
interface MyApi {}
