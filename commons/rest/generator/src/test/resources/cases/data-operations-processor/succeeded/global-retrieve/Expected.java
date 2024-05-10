package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.test.MyOperations", "dev.apres.scaffolding.rest.generator.DataOperationsProcessor" })
@OpenApi(
    spec = "src/test/resources/test-spec.json",
    queries = "dev/apres/scaffolding/rest/generator/test/test-operations.yaml",
    implementation = OpenApi.Implementation.JDBC,
    operations = {  },
    reportEndpoint = "",
    reports = {  },
    sources = {
        @OpenApi.Source(
            implementation=OpenApi.Implementation.TABLE,
            db="oltp",
            operations = {
                @OpenApi.Operation( value="retrieveGlobalEntity", action=Action.RETRIEVE, entity="GlobalEntity" )
            }
        ) }
)
interface _MyOperations_DataOperations {
}
