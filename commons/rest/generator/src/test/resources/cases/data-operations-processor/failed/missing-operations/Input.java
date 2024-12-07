package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.DataOperations;

@DataOperations(
    operations = "operations.yaml",
    openApiSpec = "openapi.json",
    sources = {}
)
interface MyOperations {}
