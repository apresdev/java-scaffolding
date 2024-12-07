package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.DataOperations;

@DataOperations(
    operations = "src/test/resources/cases/data-operations-processor/succeeded/queries-only/test-operations.yaml",
    openApiSpec = "src/test/resources/test-spec.json",
    reportEndpoint = "executeReport",
    sources = {}
)
interface MyOperations {}
