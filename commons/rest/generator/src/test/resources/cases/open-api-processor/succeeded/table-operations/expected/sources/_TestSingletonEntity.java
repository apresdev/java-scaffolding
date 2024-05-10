package dev.apres.scaffolding.rest.generator.test;

import dev.apres.scaffolding.db.table.TestTableConnector;
import dev.apres.scaffolding.generator.data.Generate;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.test.models.SingletonEntity;
import dev.apres.scaffolding.rest.generator.test.models._SingletonEntityInput_Generator;
import dev.apres.scaffolding.rest.javalin.TestResource;
import java.lang.Exception;
import java.lang.String;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import org.junit.jupiter.api.Test;

/**
 * Provides a suite of tests that tests all resource operations that apply to the {@link _TestSingletonEntity} model.
 */
@Generated({ "dev.apres.scaffolding.rest.generator.test.cases.IntegrationTestGeneratorImpl" })
interface _TestSingletonEntity extends TestTableConnector, TestResource {
  @Nonnull
  default String getSingletonEntitySchema() {
    return "properties:\n"
           + "  createdAt:\n"
           + "    format: date-time\n"
           + "    description: tests an read only property\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "  deletedAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "  address:\n"
           + "    description: tests an inner class\n"
           + "    properties:\n"
           + "      address2:\n"
           + "        example: null\n"
           + "      city:\n"
           + "        description: tests an referenced class\n"
           + "        properties:\n"
           + "          name:\n"
           + "            example: null\n"
           + "        example: null\n"
           + "      address1:\n"
           + "        description: \"\"\n"
           + "        example: null\n"
           + "      state:\n"
           + "        description: tests an nested reference class\n"
           + "        properties:\n"
           + "          name:\n"
           + "            example: null\n"
           + "        example: null\n"
           + "    example: null\n"
           + "  values:\n"
           + "    description: tests the list generator\n"
           + "    items:\n"
           + "      example: null\n"
           + "    example: null\n"
           + "  count:\n"
           + "    description: tests a calculated field\n"
           + "    x-apres-calculated: true\n"
           + "    example: null\n"
           + "  id:\n"
           + "    format: uuid\n"
           + "    example: null\n"
           + "  secret:\n"
           + "    description: tests the @Secret annotation\n"
           + "    x-apres-data-classification: sensitive\n"
           + "    example: null\n"
           + "  updatedAt:\n"
           + "    format: date-time\n"
           + "    readOnly: true\n"
           + "    example: null\n"
           + "required:\n"
           + "- id\n"
           + "- values\n"
           + "x-apres-ownership: user\n"
           + "example: null\n";
  }

  /**
   * Tests upserting a {@link SingletonEntity}.
   */
  @Test
  default void testUpsertSingletonEntity() throws Exception {
    // Generate the input parameters
    final var generator = new Generate(-1159407525341548963L);
    final var collectionId = generator.hostname();
    final var globalEntityId = generator.uuid();
    final var createInput = _SingletonEntityInput_Generator.generate(generator);

    // First create the item
    final var created = upsertResource(
        Messages.format(
            "/collection/{}/global-entities/{}/singleton-entity", collectionId, globalEntityId
        ),
        SingletonEntity.class,
        createInput,
        getSingletonEntitySchema()
    );

    // Next, update the item
    final var updateInput = _SingletonEntityInput_Generator.generate(generator);
    final var output = upsertResource(
        Messages.format(
            "/collection/{}/global-entities/{}/singleton-entity", collectionId, globalEntityId, created.id()
        ),
        SingletonEntity.class,
        updateInput,
        getSingletonEntitySchema()
    );

    assertInputMatchesOutput(updateInput, output);
  }
}
