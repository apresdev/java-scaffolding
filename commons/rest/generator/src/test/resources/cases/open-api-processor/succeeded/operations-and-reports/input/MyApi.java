package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.OpenApi;

@OpenApi(
    spec = "src/test/resources/test-spec.json",
    queries = "test-operations.yaml",
    operations = {
        @OpenApi.Operation("listMyData"),
        @OpenApi.Operation("searchMyData"),
        @OpenApi.Operation("getMyData")
    },
    reportEndpoint = "executeReport",
    reports = {
        @OpenApi.Operation("report1")
    }
)
interface MyApi {}
