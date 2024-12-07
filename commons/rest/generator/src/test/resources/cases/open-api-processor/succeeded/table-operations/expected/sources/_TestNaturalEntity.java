package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TestTableConnector;
import dev.apres.scaffolding.db.table._TableKey;
import dev.apres.scaffolding.generator.data.Generate;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.test.models.NaturalEntity;
import dev.apres.scaffolding.rest.generator.test.models.NaturalEntityInput;
import dev.apres.scaffolding.rest.generator.test.models._NaturalEntityInput_Generator;
import dev.apres.scaffolding.rest.javalin.TestResource;
import dev.apres.scaffolding.rest.javalin.data.Tenant;
import dev.apres.scaffolding.rest.javalin.data._Tenant;
import java.lang.Exception;
import java.lang.String;
import java.util.function.Function;
import java.util.stream.IntStream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Provides a suite of tests that tests all resource operations that apply to the {@link _TestNaturalEntity} model.
 */
@Generated({ "dev.apres.scaffolding.rest.generator.test.cases.IntegrationTestGeneratorImpl" })
interface _TestNaturalEntity extends TestTableConnector, TestResource {
  @Nonnull
  default String getNaturalEntitySchema() {
    return "properties:\n"
           + "  createdAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "  bar:\n"
           + "    example: null\n"
           + "  deletedAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "  id:\n"
           + "    pattern: \"[a-z]{5}\"\n"
           + "    example: null\n"
           + "  updatedAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "x-apres-ownership: tenant\n"
           + "example: null\n";
  }

  /**
   * Tests listing a collection of {@link NaturalEntity}.
   */
  @Test
  default void testListNaturalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(-28132436513383504L);
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Tenant.class, _Tenant.builder().id(tenant()).build()))
        .build();

    // Create a unique id generator.
    final var idGenerator = Generate.unique( () -> generator.pattern("[a-z]{5}") );

    // Have the id provider generate unique ids.
    final Function<NaturalEntityInput, ?> idProvider = entity -> idGenerator.get();

    // Generate a collection of input items
    final var input = IntStream.rangeClosed(1, 10)
        .mapToObj( round ->
                       _NaturalEntityInput_Generator.generate(generator)
        )
        .toList();

    // Clear the contents of the target collection.
    purgeCollection("", NaturalEntity.class, collection );

    // Add each item directly to the database.
    input.forEach( item ->
                       Assertions.assertDoesNotThrow(
                           () -> createTableItem(
                               "",
                               NaturalEntity.class,
                               collection,
                               NaturalEntityInput.class,
                               item,
                               idProvider
                           )
                       )
    );
    // Next, list the items from the collection
    final var output = listResource(
        Messages.format(
            "/natural-entities"
        ),
        NaturalEntity.class,
        getNaturalEntitySchema()
    );
  }

  /**
   * Tests creation of a new {@link NaturalEntity}.
   */
  @Test
  default void testCreateNaturalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(4821560112656203559L);
    final var naturalEntityId = generator.pattern("[a-z]{5}");
    createResource(
        Messages.format(
            "/natural-entities/{}", naturalEntityId
        ),
        NaturalEntity.class,
        _NaturalEntityInput_Generator.generate(generator),
        getNaturalEntitySchema()
    );
  }

  /**
   * Tests retrieving an existing {@link NaturalEntity}.
   */
  @Test
  default void testRetrieveNaturalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(-327362036778080564L);
    final var naturalEntityId = generator.pattern("[a-z]{5}");
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Tenant.class, _Tenant.builder().id(tenant()).build()))
        .build();


    final var createInput = _NaturalEntityInput_Generator.generate(generator);
    final Function<NaturalEntityInput, ?> idProvider = entity -> naturalEntityId;

    // Add the item directly to the database.
    final var created = createTableItem(
        "",
        NaturalEntity.class,
        collection,
        NaturalEntityInput.class,
        createInput,
        idProvider
    );
    // Next, retrieve the item
    final var output = retrieveResource(
        Messages.format(
            "/natural-entities/{}", created.id()
        ),
        NaturalEntity.class,
        getNaturalEntitySchema()
    );
    assertInputMatchesOutput(createInput, output);
  }

  /**
   * Tests updating an existing {@link NaturalEntity}.
   */
  @Test
  default void testUpdateNaturalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(9221440071838282554L);
    final var naturalEntityId = generator.pattern("[a-z]{5}");
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Tenant.class, _Tenant.builder().id(tenant()).build()))
        .build();


    final var createInput = _NaturalEntityInput_Generator.generate(generator);
    final Function<NaturalEntityInput, ?> idProvider = entity -> naturalEntityId;

    // Add the item directly to the database.
    final var created = createTableItem(
        "",
        NaturalEntity.class,
        collection,
        NaturalEntityInput.class,
        createInput,
        idProvider
    );
    // Next, update the item
    final var updateInput = _NaturalEntityInput_Generator.generate(generator);
    final var output = updateResource(
        Messages.format(
            "/natural-entities/{}", created.id()
        ),
        NaturalEntity.class,
        updateInput,
        getNaturalEntitySchema()
    );
    assertInputMatchesOutput(updateInput, output);
  }

  /**
   * Tests deleting an existing {@link NaturalEntity}.
   */
  @Test
  default void testDeleteNaturalEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(1818286737828571745L);
    final var naturalEntityId = generator.pattern("[a-z]{5}");
    // Generate a collection identifier for the table
    final var collection = _TableKey.builder()
        .addEntity(EntityIdentifier.of(Tenant.class, _Tenant.builder().id(tenant()).build()))
        .build();


    final var createInput = _NaturalEntityInput_Generator.generate(generator);
    final Function<NaturalEntityInput, ?> idProvider = entity -> naturalEntityId;

    // Add the item directly to the database.
    final var created = createTableItem(
        "",
        NaturalEntity.class,
        collection,
        NaturalEntityInput.class,
        createInput,
        idProvider
    );
    // Next, delete the item
    deleteResource(
        Messages.format(
            "/natural-entities/{}", created.id()
        )
    );

    // Next, try to delete it again, this time it should fail with a 404 Not Found
    deleteResource(
        Messages.format(
            "/natural-entities/{}", created.id()
        ),
        404
    );
  }
}
