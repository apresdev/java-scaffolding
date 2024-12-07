package dev.apres.scaffolding.rest.generator.test;

import java.util.Locale;

import dev.apres.scaffolding.rest.generator.OpenApi;

@OpenApi(
    spec = "src/test/resources/test-spec.json",
    queries = "test-operations.yaml",
    reportEndpoint = "executeReport",
    reports = {
        @OpenApi.Operation("report2")
    }
)
interface MyApi {}
