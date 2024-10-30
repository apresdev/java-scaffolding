package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TestTableConnector;
import dev.apres.scaffolding.db.table._TableKey;
import dev.apres.scaffolding.generator.data.Generate;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.test.models.GlobalEntity;
import dev.apres.scaffolding.rest.generator.test.models.GlobalEntityInput;
import dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Generator;
import dev.apres.scaffolding.rest.javalin.TestResource;
import dev.apres.scaffolding.rest.javalin.data.Global;
import dev.apres.scaffolding.rest.javalin.data._Global;
import java.lang.Exception;
import java.lang.String;
import java.util.function.Function;
import java.util.stream.IntStream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Provides a suite of tests that tests all resource operations that apply to the {@link _TestGlobalEntity} model.
 */
@Generated({ "dev.apres.scaffolding.rest.generator.test.cases.IntegrationTestGeneratorImpl" })
interface _TestGlobalEntity extends TestTableConnector, TestResource {
  @Nonnull
  default String getGlobalEntitySchema() {
    return "properties:\n"
           + "  createdAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "  deletedAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "  foo:\n"
           + "    example: null\n"
           + "  id:\n"
           + "    format: uuid\n"
           + "    example: null\n"
           + "  updatedAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "example: null\n";
  }

  /**
   * Tests listing a collection of {@link GlobalEntity}.
   */
  @Test
  default void testListGlobalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(7202991127713165961L);
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Global.class, _Global.builder().build()))
        .build();

    final Function<GlobalEntityInput, ?> idProvider = TableDbConnector::defaultIdentifier;

    // Generate a collection of input items
    final var input = IntStream.rangeClosed(1, 10)
        .mapToObj( round ->
                       _GlobalEntityInput_Generator.generate(generator)
        )
        .toList();

    // Clear the contents of the target collection.
    purgeCollection("", GlobalEntity.class, collection );

    // Add each item directly to the database.
    input.forEach( item ->
                       Assertions.assertDoesNotThrow(
                           () -> createTableItem(
                               "",
                               GlobalEntity.class,
                               collection,
                               GlobalEntityInput.class,
                               item,
                               idProvider
                           )
                       )
    );
    // Next, list the items from the collection
    final var output = listResource(
        Messages.format(
            "/global-entities"
        ),
        GlobalEntity.class,
        getGlobalEntitySchema()
    );
  }

  /**
   * Tests creation of a new {@link GlobalEntity}.
   */
  @Test
  default void testCreateGlobalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(-7073506175278614561L);
    createResource(
        Messages.format(
            "/global-entities"
        ),
        GlobalEntity.class,
        _GlobalEntityInput_Generator.generate(generator),
        getGlobalEntitySchema()
    );
  }

  /**
   * Tests retrieving an existing {@link GlobalEntity}.
   */
  @Test
  default void testRetrieveGlobalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(-664255542341313088L);
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Global.class, _Global.builder().build()))
        .build();


    final var createInput = _GlobalEntityInput_Generator.generate(generator);
    final Function<GlobalEntityInput, ?> idProvider = TableDbConnector::defaultIdentifier;

    // Add the item directly to the database.
    final var created = createTableItem(
        "",
        GlobalEntity.class,
        collection,
        GlobalEntityInput.class,
        createInput,
        idProvider
    );
    // Next, retrieve the item
    final var output = retrieveResource(
        Messages.format(
            "/global-entities/{}", created.id()
        ),
        GlobalEntity.class,
        getGlobalEntitySchema()
    );
    assertInputMatchesOutput(createInput, output);
  }

  /**
   * Tests updating an existing {@link GlobalEntity}.
   */
  @Test
  default void testUpdateGlobalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(-8134457973425893178L);
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Global.class, _Global.builder().build()))
        .build();


    final var createInput = _GlobalEntityInput_Generator.generate(generator);
    final Function<GlobalEntityInput, ?> idProvider = TableDbConnector::defaultIdentifier;

    // Add the item directly to the database.
    final var created = createTableItem(
        "",
        GlobalEntity.class,
        collection,
        GlobalEntityInput.class,
        createInput,
        idProvider
    );
    // Next, update the item
    final var updateInput = _GlobalEntityInput_Generator.generate(generator);
    final var output = updateResource(
        Messages.format(
            "/global-entities/{}", created.id()
        ),
        GlobalEntity.class,
        updateInput,
        getGlobalEntitySchema()
    );
    assertInputMatchesOutput(updateInput, output);
  }

  /**
   * Tests deleting an existing {@link GlobalEntity}.
   */
  @Test
  default void testDeleteGlobalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(2247252552186285687L);
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Global.class, _Global.builder().build()))
        .build();


    final var createInput = _GlobalEntityInput_Generator.generate(generator);
    final Function<GlobalEntityInput, ?> idProvider = TableDbConnector::defaultIdentifier;

    // Add the item directly to the database.
    final var created = createTableItem(
        "",
        GlobalEntity.class,
        collection,
        GlobalEntityInput.class,
        createInput,
        idProvider
    );
    // Next, delete the item
    deleteResource(
        Messages.format(
            "/global-entities/{}", created.id()
        )
    );

    // Next, try to delete it again, this time it should fail with a 404 Not Found
    deleteResource(
        Messages.format(
            "/global-entities/{}", created.id()
        ),
        404
    );
  }
}
