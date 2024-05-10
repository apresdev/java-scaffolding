package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.DataOperations;
import dev.apres.scaffolding.rest.generator.Source;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.Table.EntityPattern;
import dev.apres.scaffolding.rest.generator.Table.OperationsPattern;

@DataOperations(
    operations = "src/test/resources/cases/data-operations-processor/succeeded/global-retrieve/test-operations.yaml",
    openApiSpec = "src/test/resources/test-spec.json",
    sources = {
        @Source(
            table = @Table(
                db = "oltp",
                entities = @EntityPattern(
                    includeEntities = { "GlobalEntity" }
                ),
                operations = @OperationsPattern(
                    includeOperations = { Action.RETRIEVE }
                )
            )
        )
    }
)
interface MyOperations {}
