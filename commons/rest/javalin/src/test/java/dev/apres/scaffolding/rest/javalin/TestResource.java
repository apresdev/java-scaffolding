package dev.apres.scaffolding.rest.javalin;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.Truth;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion.VersionFlag;

import dev.apres.scaffolding.date.ZonedDateTimeSubject;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rest.RestResponse;
import dev.apres.scaffolding.type.TypeWrapper;

public interface TestResource extends TestHttp {

  // We may want to move this into a separate Dagger Module in the future...
  default <T> void validate(@Nonnull final T value, @Nonnull final String schema) {
    final var jsonNode = json().serialize(value).asString();

    // This creates a schema factory that will use Draft 2020-12 as the default if $schema is not specified
    // in the schema data. If $schema is specified in the schema data then that schema dialect will be used
    // instead and this version is ignored.
    final var jsonSchemaFactory = JsonSchemaFactory.getInstance(VersionFlag.V202012, builder ->
        // This creates a mapping from $id which starts with https://www.example.org/ to the retrieval URI classpath:schema/
        builder.schemaMappers(schemaMappers -> schemaMappers.mapPrefix("https://www.example.org/", "classpath:schema/"))
    );

    // Due to the mapping the schema will be retrieved from the classpath at classpath:schema/example-main.json.
    // If the schema data does not specify an $id the absolute IRI of the schema location will be used as the $id.
    final var jsonSchema = jsonSchemaFactory.getSchema(schema, InputFormat.YAML);

    final var assertions = jsonSchema.validate(jsonNode, InputFormat.JSON, executionContext -> {
      // By default, since Draft 2019-09 the format keyword only generates annotations and not assertions
      executionContext.getExecutionConfig().setFormatAssertionsEnabled(true);
    });

    Truth.assertThat(assertions).isEmpty();

  }

  /**
   * Lists all resources from the backend and validates the data model using the given schema.
   *
   * @param path The path to the resource collection.
   * @param outputClass The class representing the entity.
   * @param schema The JSON schema used to validate the entities from the backend.
   * @param <T> The entity type.
   * @return The list of resources from the backend.
   * @throws IOException if an I/O error occurs while communicating with the backend.
   * @throws InterruptedException if the operation was interrupted
   */
  default <T> List<T> listResource(
      @Nonnull final String path,
      @Nonnull final Class<T> outputClass,
      @Nonnull final String schema
  ) throws IOException, InterruptedException {
    final var response = get(path);

    // Receive the response.
    final RestResponse<List<T>> data = read(
        response,
        TypeWrapper.of(List.class, outputClass),
        200
    );

    final var output = data.data();
    Truth.assertThat(output).isNotNull();

    output.forEach(item -> validate(item, schema));

    return output;

  }

  /**
   * Lists all resources from the backend.
   *
   * @param path The path to the resource collection.
   * @param outputClass The class representing the entity.
   * @param <T> The entity type.
   * @return The list of resources from the backend.
   * @throws IOException if an I/O error occurs while communicating with the backend.
   * @throws InterruptedException if the operation was interrupted
   */
  default <T> List<T> listResource(
      @Nonnull final String path,
      @Nonnull final Class<T> outputClass
  ) throws IOException, InterruptedException {
    final var response = get(path);

    // Receive the response.
    final RestResponse<List<T>> data = read(
        response,
        TypeWrapper.of(List.class, outputClass),
        200
    );

    final var output = data.data();
    Truth.assertThat(output).isNotNull();

    return output;

  }

  default <I extends PropertyBasedObject<I>, O extends PropertyBasedObject<O> & Createable> O createResource(
      @Nonnull final String path,
      @Nonnull final Class<O> outputClass,
      @Nonnull final I input,
      @Nonnull final String schema
  ) throws IOException, InterruptedException {
    final var response = post(path, input);

    // Receive the response.
    final RestResponse<O> data = read(response, TypeWrapper.of(outputClass), 201);
    final var output = data.data();
    Truth.assertThat(output).isNotNull();

    // Validate the properties.
    assertInputMatchesOutput(input, output);

    Truth.assertThat(output.createdAt()).isNotNull();

    if (output instanceof Identifiable<?>) {
      Truth.assertThat(((Identifiable<?>) output).id()).isNotNull();
    }
    if (output instanceof Updateable) {
      Truth.assertThat(((Updateable) output).updatedAt()).isEqualTo(output.createdAt());
    }
    if (output instanceof Deleteable) {
      Truth.assertThat(((Deleteable) output).deletedAt()).isNull();
    }

    validate(output, schema);

    return output;
  }

  default <T> T retrieveResource(
      @Nonnull final String path,
      @Nonnull final Class<T> outputClass,
      @Nonnull final String schema
  ) throws IOException, InterruptedException {
    final var response = get(path);

    // Receive the response.
    final RestResponse<T> data = read(response, TypeWrapper.of(outputClass), 200);
    final var output = data.data();
    Truth.assertThat(output).isNotNull();

    validate(output, schema);

    return output;
  }

  default <I extends PropertyBasedObject<I>, O extends PropertyBasedObject<O> & Createable> O updateResource(
      @Nonnull final String path,
      @Nonnull final Class<O> outputClass,
      @Nonnull final I input,
      @Nonnull final String schema
  ) throws IOException, InterruptedException {
    final var response = put(path, input);

    // Receive the response.
    final RestResponse<O> data = read(response, TypeWrapper.of(outputClass), 200);
    final var output = data.data();
    Truth.assertThat(output).isNotNull();

    // Validate the properties.
    assertInputMatchesOutput(input, output);

    Truth.assertThat(output.createdAt()).isNotNull();

    if (output instanceof Identifiable<?>) {
      Truth.assertThat(((Identifiable<?>) output).id()).isNotNull();
    }
    if (output instanceof Updateable) {
      Truth.assertThat(((Updateable) output).updatedAt()).isNotEqualTo(output.createdAt());
    }
    if (output instanceof Deleteable) {
      Truth.assertThat(((Deleteable) output).deletedAt()).isNull();
    }

    validate(output, schema);
    return output;
  }

  default void deleteResource(@Nonnull final String path) throws IOException, InterruptedException {
    deleteResource(path, 204);
  }

  default void deleteResource(
      @Nonnull final String path,
      final int expectedStatus
  ) throws IOException, InterruptedException {
    final var response = delete(path);

    // Receive the response.
    Truth.assertThat(response.statusCode()).isEqualTo(expectedStatus);
  }

  default <I extends PropertyBasedObject<I>, O extends PropertyBasedObject<O> & Createable> O upsertResource(
      @Nonnull final String path,
      @Nonnull final Class<O> outputClass,
      @Nonnull final I input,
      @Nonnull final String schema
  ) throws IOException, InterruptedException {
    final var response = put(path, input);

    // Receive the response.
    final RestResponse<O> data = read(response, TypeWrapper.of(outputClass), 200);
    final var output = data.data();
    Truth.assertThat(output).isNotNull();

    // Validate the properties.
    assertInputMatchesOutput(input, output);

    Truth.assertThat(output.createdAt()).isNotNull();

    if (output instanceof Identifiable<?>) {
      Truth.assertThat(((Identifiable<?>) output).id()).isNotNull();
    }
    if (output instanceof Updateable) {
      Truth.assertThat(((Updateable) output).updatedAt()).isNotNull();
    }
    if (output instanceof Deleteable) {
      Truth.assertThat(((Deleteable) output).deletedAt()).isNull();
    }

    validate(output, schema);
    return output;

  }

  /**
   * Removes all resources from the backend following the standard list + CRUD syntax (e.g. GET on the collection to list, then DELETE on the
   * collection + id to remove.
   *
   * @param collectionPath The path to the collection.
   * @param clazz The class representing the entity.
   * @param <I> The Identifier type.
   * @param <T> The entity type.
   * @throws IOException if an I/O error occurs while communicating with the backend.
   * @throws InterruptedException if the operation was interrupted
   */
  default <I, T extends Identifiable<I>> void removeAllResources(
      @Nonnull final String collectionPath,
      @Nonnull final Class<T> clazz
  ) throws IOException,
           InterruptedException {

    // Next, list the items from the collection
    final var resources = listResource(collectionPath, clazz);

    for (final var resource : resources) {
      deleteResource(Messages.format("{}/{}", collectionPath, resource.id().toString()));
    }
  }

  default <I, O> void assertInputMatchesOutput(
      @Nonnull final I input,
      @Nonnull final O output
  ) {
    assertInputMatchesOutput(input, output, "");
  }

  default <I, O> void assertInputMatchesOutput(
      @Nullable final I input,
      @Nullable final O output,
      @Nonnull final String path
  ) {

    if (input instanceof final List<?> inputList
        && output instanceof final List<?> outputList) {

      assertListInputMatchesOutput(path, inputList, outputList);

      return;
    }

    if (input instanceof final PropertyBasedObject<?> inputObject
        && output instanceof final PropertyBasedObject<?> outputObject) {

      assertPropertyInputMatchesOutput(path, inputObject, outputObject);

      return;
    }

    if (input instanceof final ZonedDateTime inputDate
        && output instanceof final ZonedDateTime outputDate) {
      ZonedDateTimeSubject.assertThat(inputDate).isEqualTo(outputDate);
      return;
    }

    Truth.assertWithMessage(
            Messages.format("path {} should be equal", path)
        )
        .that(output).isEqualTo(input);
  }

  private void assertPropertyInputMatchesOutput(
      final @Nonnull String path,
      final PropertyBasedObject<?> inputObject,
      final PropertyBasedObject<?> outputObject
  ) {
    inputObject.propertyNames().forEach(property -> {
      final var inputValue = inputObject.get(property);
      final var outputValue = outputObject.get(property);
      assertInputMatchesOutput(inputValue, outputValue, path + "/" + property);
    });
  }

  private void assertListInputMatchesOutput(final @Nonnull String path, final List<?> inputList, final List<?> outputList) {
    Truth.assertWithMessage(
            Messages.format("path {} properties should have had the same size", path)
        )
        .that(inputList).hasSize(outputList.size());

    for (var i = 0; i < inputList.size(); i++) {
      assertInputMatchesOutput(inputList.get(i), outputList.get(i), path + "/" + i);
    }
  }

}
