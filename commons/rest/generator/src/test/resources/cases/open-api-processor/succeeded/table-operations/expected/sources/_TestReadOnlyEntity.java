package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TestTableConnector;
import dev.apres.scaffolding.db.table._TableKey;
import dev.apres.scaffolding.generator.data.Generate;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.test.models.ReadOnlyEntity;
import dev.apres.scaffolding.rest.generator.test.models._ReadOnlyEntity_Generator;
import dev.apres.scaffolding.rest.javalin.TestResource;
import dev.apres.scaffolding.rest.javalin.data.Global;
import dev.apres.scaffolding.rest.javalin.data._Global;
import java.lang.Exception;
import java.lang.String;
import java.util.stream.IntStream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Provides a suite of tests that tests all resource operations that apply to the {@link _TestReadOnlyEntity} model.
 */
@Generated({ "dev.apres.scaffolding.rest.generator.test.cases.IntegrationTestGeneratorImpl" })
interface _TestReadOnlyEntity extends TestTableConnector, TestResource {
  @Nonnull
  default String getReadOnlyEntitySchema() {
    return "properties:\n"
           + "  name:\n"
           + "    example: null\n"
           + "  id:\n"
           + "    format: uuid\n"
           + "    example: null\n"
           + "required:\n"
           + "- id\n"
           + "- name\n"
           + "example: null\n";
  }

  /**
   * Tests listing a collection of {@link ReadOnlyEntity}.
   */
  @Test
  default void testListReadOnlyEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(3447043399396035937L);
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Global.class, _Global.builder().build()))
        .build();


    // Generate a collection of input items
    final var input = IntStream.rangeClosed(1, 10)
        .mapToObj( round ->
                       _ReadOnlyEntity_Generator.generate(generator)
        )
        .toList();

    // Add each item directly to the database.
    input.forEach( item ->
                       Assertions.assertDoesNotThrow(
                           () -> createTableItem(
                               "",
                               ReadOnlyEntity.class,
                               collection,
                               ReadOnlyEntity.class,
                               item,
                               TableDbConnector::defaultIdentifier
                           )
                       )
    );
    // Next, list the items from the collection
    final var output = listResource(
        Messages.format(
            "/read-only-entities"
        ),
        ReadOnlyEntity.class,
        getReadOnlyEntitySchema()
    );
  }
}
