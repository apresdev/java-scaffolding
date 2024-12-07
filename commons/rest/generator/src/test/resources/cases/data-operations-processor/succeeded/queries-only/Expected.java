package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.OpenApi;
import javax.annotation.processing.Generated;

@Generated({
    "dev.apres.scaffolding.rest.generator.test.MyOperations",
    "dev.apres.scaffolding.rest.generator.DataOperationsProcessor"
})
@OpenApi(
    spec = "src/test/resources/test-spec.json",
    queries = "dev/apres/scaffolding/rest/generator/test/test-operations.yaml",
    implementation = OpenApi.Implementation.JDBC,
    operations = {
        @OpenApi.Operation("myFirstOperation"),
        @OpenApi.Operation("mySecondOperation"),
        @OpenApi.Operation("myThirdOperation")
    },
    reportEndpoint = "executeReport",
    reports = {
        @OpenApi.Operation("report1"),
        @OpenApi.Operation("report2") },
    sources = {}
)
interface _MyOperations_DataOperations {}
