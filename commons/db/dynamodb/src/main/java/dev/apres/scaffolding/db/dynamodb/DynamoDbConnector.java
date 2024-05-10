package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.util.English.pluralize;
import static java.util.Map.entry;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.StreamSupport;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import com.google.common.annotations.VisibleForTesting;
import org.slf4j.Logger;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverterProvider;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableMetadata;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument;
import software.amazon.awssdk.enhanced.dynamodb.model.GetItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.ExecuteStatementRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.Select;

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.ItemAlreadyExistsException;
import dev.apres.scaffolding.db.ItemNotFoundException;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.TableListResponse;
import dev.apres.scaffolding.db.table._EntityIdentifier;
import dev.apres.scaffolding.db.table._TableListResponse;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.log.LogAware;
import dev.apres.scaffolding.log.Logs;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;

// The majority of imports are from the DynamoDB client libraries.  Not much we can do about this.
@SuppressWarnings({ "PMD.ExcessiveImports", "PMD.GuardLogStatement", "PMD.GodClass" })
    /* default */  class DynamoDbConnector implements TableDbConnector, Initializable, LogAware {

  /**
   * The logger for the class.
   */
  private static final Logger LOG = Logs.get(DynamoDbConnector.class);
  /**
   * The log property name for the DynamoDb configuration name.
   */
  private static final String LOG_NAME = "name";
  /**
   * The log property name for the DynamoDb table.
   */
  private static final String LOG_TABLE = "table";
  /**
   * The log property name for the DynamoDb endpoint.
   */
  private static final String LOG_ENDPOINT = "endpoint";
  /**
   * The log property name for the DynamoDb entity class.
   */
  private static final String LOG_ENTITY = "entity";
  /**
   * The name of the inputClass method argument.
   */
  public static final String ARGUMENT_INPUT_CLASS = "inputClass";
  /**
   * The name of the outputClass method argument.
   */
  public static final String ARGUMENT_OUTPUT_CLASS = "outputClass";
  /**
   * The name of the item method argument.
   */
  public static final String ARGUMENT_ITEM = "item";
  /**
   * The name of the identifier method argument.
   */
  public static final String ARGUMENT_IDENTIFIER = "identifier";
  /**
   * The name of the entityClass method argument.
   */
  public static final String ARGUMENT_ENTITY_CLASS = "entityClass";
  /**
   * The name of the collection method argument.
   */
  public static final String ARGUMENT_COLLECTION = "collection";
  /**
   * The configuration used to control which DynamoDB table to connect to.
   */
  private final DynamoDbConfig config;
  /**
   * The DynamoDB client, used for raw DynamoDB commands.
   */
  @VisibleForTesting
  DynamoDbClient client;
  /**
   * The Enhanced DynamoDB client, used for working with EnhancedDocuments.
   */
  @VisibleForTesting
  DynamoDbEnhancedClient enhancedClient;
  /**
   * The EnhancedDocument representation of the target DynamoDB table.
   */
  @VisibleForTesting
  DynamoDbTable<EnhancedDocument> table;
  /**
   * The Serde used to convert models to and from JSON.
   */
  private Serde serde;

  /**
   * Creates an instance of a DynamoDbConnector.
   *
   * @param config The configuration used to control which DynamoDB table to connect to.
   */
  /* default */ DynamoDbConnector(@Nonnull final DynamoDbConfig config) {
    this.config = config;
  }

  @Override
  public void init() {

    // Extract the optional parameters.
    final var endpoint = Optional.ofNullable(this.config.endpoint()).orElse("");
    final var accessKey = Optional.ofNullable(this.config.accessKey()).orElse("");
    final var secretKey = Optional.ofNullable(this.config.secretKey()).orElse("");

    log().atInfo()
        .setMessage("initializing connector")
        .addKeyValue(LOG_NAME, this.config.name())
        .addKeyValue(LOG_TABLE, this.config.table())
        .log();

    // Configure an instance of the standard DynamoDbClient.
    final var builder = DynamoDbClient.builder()
        .region(Region.of(this.config.region()));

    // Initialize the endpoint.
    // This is mostly used for testing purposes.
    if (!endpoint.isEmpty()) {

      log().atInfo()
          .setMessage("overriding endpoint")
          .addKeyValue(LOG_NAME, this.config.name())
          .addKeyValue(LOG_ENDPOINT, this.config.endpoint())
          .log();

      builder.endpointOverride(
          URI.create(endpoint)
      );
    }

    // Initialize the credential provider.
    // This is mostly used for testing purposes.
    if (!accessKey.isEmpty()) {
      log().atInfo()
          .setMessage("using static credentials")
          .addKeyValue(LOG_NAME, this.config.name())
          .log();

      builder.credentialsProvider(
          StaticCredentialsProvider.create(
              AwsBasicCredentials.create(
                  accessKey,
                  secretKey
              )
          )
      );
    }

    // Build the client.
    this.client = builder.build();

    // Also build the enhanced client.
    this.enhancedClient = DynamoDbEnhancedClient.builder()
        .dynamoDbClient(this.client)
        .build();

    this.table = this.buildTable();
  }

  @Override
  public <InputT extends PropertyBasedObject<InputT>, OutputT extends Createable> OutputT create(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(outputClass, ARGUMENT_OUTPUT_CLASS);
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(inputClass, ARGUMENT_INPUT_CLASS);
    Check.notNull(item, ARGUMENT_ITEM);

    log().atTrace()
        .setMessage("creating new item")
        .addKeyValue(LOG_NAME, this.config.name())
        .addKeyValue(LOG_ENTITY, outputClass.getSimpleName())
        .log();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Invoke the "create" action.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    return this.doCreate(
        collection,
        outputClass,
        item,
        input -> {
          if (input instanceof final Identifiable<?> identifiable) {
            return identifiable.id();
          } else {
            return UUID.randomUUID().toString();
          }
        }
    );
  }

  @Override
  public <I, T extends Identifiable<I>> T retrieve(
      @Nonnull final Class<T> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);

    log().atTrace()
        .setMessage("retrieving item")
        .addKeyValue(LOG_NAME, this.config.name())
        .addKeyValue(LOG_ENTITY, entityClass.getSimpleName())
        .log();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute GetItem
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    try {
      final var document = table.getItem(
          GetItemEnhancedRequest.builder()
              .key(
                  Key.builder()
                      .partitionValue(collection.toString())
                      .sortValue(
                          _EntityIdentifier.builder()
                              .entity(EntityName.fromClass(entityClass))
                              .identifier(identifier)
                              .build()
                              .toString()
                      )
                      .build()
              )
              .build()
      );

      if (document == null || document.getString("deletedAt") != null) {
        throw new ItemNotFoundException(
            SimpleMessage.of(
                "could not retrieve item {}, an item the id {} in the collection {} does not exist",
                entityClass.getSimpleName(),
                identifier,
                collection.toString()
            )
        );
      }

      return this.buildItem(entityClass, document);

    } catch (final SdkException cause) {
      throw new DbException(
          SimpleMessage.of(
              "could not retrieve {} with id {} in the collection {}",
              entityClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          cause
      );
    }
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Updateable & Identifiable<IdT>> OutputT update(
      @Nonnull final Class<OutputT> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    final var now = Instant.now();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);
    Check.notNull(item, ARGUMENT_ITEM);

    log().atTrace()
        .setMessage("updated existing item")
        .addKeyValue(LOG_NAME, this.config.name())
        .addKeyValue(LOG_ENTITY, entityClass.getSimpleName())
        .log();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Build the enhanced document.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var builder = this.buildDocument(collection, item);

    // Set the identifier from the user supplied identifier.
    builder.putString("id", identifier);

    // Set the mutation timestamps.
    builder.putString("updatedAt", now.toString());
    builder.remove("deletedAt");

    // Set the partition and sort keys automatically
    builder.putString("pk", collection.toString());
    builder.putString("sk", _EntityIdentifier.builder()
        .entity(EntityName.fromClass(entityClass))
        .identifier(identifier)
        .build()
        .toString()
    );

    // Write all null properties to the enhanced document.  We need to do this to ensure that any optional properties that were removed by the client
    // are removed from the server side.  If we omit this, then the enhanced client will assume that we do not wish alter the missing optional fields
    // and will leave them as is, which is not the desired behaviour.
    item.propertyNames()
        .stream()
        .filter(property -> null == item.get(property))
        .forEach(builder::putNull);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var document = builder.build();
    final var request =
        UpdateItemEnhancedRequest.builder(EnhancedDocument.class)
            .item(document)
            .conditionExpression(
                Expression.builder()
                    .expression("attribute_exists(pk) and attribute_exists(sk)")
                    .build()
            )
            .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final EnhancedDocument output;
    try {
      output = table.updateItem(request);
    } catch (final ConditionalCheckFailedException cause) {
      throw new ItemNotFoundException(
          SimpleMessage.of(
              "could not update {}, an item the id {} in the collection {} does not exist",
              entityClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          cause
      );
    } catch (final SdkException cause) {
      throw new DbException(
          SimpleMessage.of(
              "could not update {} with id {} in the collection {}",
              entityClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          cause
      );
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Deserialize the response.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    return this.buildItem(entityClass, output);
  }

  @Override
  public <I, T extends Deleteable & Identifiable<I>> void delete(
      @Nonnull final Class<T> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {
    final var now = Instant.now();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);

    log().atTrace()
        .setMessage("deleting item")
        .addKeyValue(LOG_NAME, this.config.name())
        .addKeyValue(LOG_ENTITY, entityClass.getSimpleName())
        .log();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute Update PartiQL
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final EntityIdentifier itemId = _EntityIdentifier.builder()
        .entity(EntityName.fromClass(entityClass))
        .identifier(identifier)
        .build();

    try {
      // Note, I'm using PartiQL instead of the extended client since I want to perform the update as a single atomic operation, conditional
      // on the item existing and not being in a deleted state.
      this.client.executeStatement(
          ExecuteStatementRequest.builder()
              .statement("UPDATE " + this.config.table() + " SET deletedAt=? WHERE pk=? AND sk=? AND deletedAt is MISSING")
              .parameters(List.of(
                  AttributeValue.fromS(now.toString()),
                  AttributeValue.fromS(collection.toString()),
                  AttributeValue.fromS(itemId.toString())
              ))
              .build()
      );
    } catch (final ConditionalCheckFailedException cause) {
      throw new ItemNotFoundException(
          SimpleMessage.of(
              "could not delete item {}, an item the id {} in the collection {} does not exist",
              entityClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          cause
      );
    } catch (final SdkException cause) {
      throw new DbException(
          SimpleMessage.of(
              "could not delete {} with id {} in the collection {}",
              entityClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          cause
      );
    }
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Createable & Updateable & Identifiable<IdT>> OutputT upsert(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(outputClass, ARGUMENT_OUTPUT_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(inputClass, ARGUMENT_INPUT_CLASS);
    Check.notNull(item, ARGUMENT_ITEM);

    log().atTrace()
        .setMessage("upserting item")
        .addKeyValue(LOG_NAME, this.config.name())
        .addKeyValue(LOG_ENTITY, outputClass.getSimpleName())
        .log();

    // TODO: Can I make this a single round trip? The difficulty is that I want to set the createdAt if and only if the item does not exist.
    //  I'm not sure how to do that yet in a putItem request...
    try {
      return this.doCreate(collection, outputClass, item, input -> identifier);
    } catch (final ItemAlreadyExistsException e) {
      return this.update(outputClass, identifier, collection, inputClass, item);
    } catch (final DbException e) {
      throw new DbException(
          SimpleMessage.of(
              "could not upsert {} with id {} in the collection {}",
              outputClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          e
      );
    }
  }

  @Override
  public <T> TableListResponse<T> list(
      @Nonnull final Class<T> entityClass,
      @Nonnull final TableKey collection,
      @Nullable final Integer limit,
      @Nullable final Integer offset
  ) {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);

    log().atTrace()
        .setMessage("listing items")
        .addKeyValue(LOG_NAME, this.config.name())
        .addKeyValue(LOG_ENTITY, entityClass.getSimpleName())
        .log();

    try {

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Count the number of items in the collection.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final var prefix = EntityIdentifier.prefix(EntityName.fromClass(entityClass));
      final var deletedAtNotExists = "attribute_not_exists(deletedAt)";

      final var countRequest = QueryRequest.builder()
          .tableName(this.config.table())
          .select(Select.COUNT)
          .keyConditionExpression("pk = :pk and begins_with(sk, :sk)")
          .expressionAttributeValues(
              Map.ofEntries(
                  entry(":pk", AttributeValue.builder().s(collection.toString()).build()),
                  entry(":sk", AttributeValue.builder().s(prefix).build())
              )
          )
          .filterExpression(deletedAtNotExists)
          .build();

      final var countResponse = this.client.query(countRequest);
      final int count = countResponse.count();

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Prepare the query request.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final var request = QueryEnhancedRequest.builder()
          .queryConditional(
              QueryConditional
                  .sortBeginsWith(
                      Key.builder()
                          .partitionValue(collection.toString())
                          .sortValue(prefix)
                          .build()
                  )
          )
          .filterExpression(
              Expression.builder()
                  .expression(deletedAtNotExists)
                  .build()
          )
          .scanIndexForward(true)
          .build();

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Execute the query.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final var results = table.query(request);
      var data = StreamSupport.stream(results.spliterator(), false)
          .flatMap((page) -> page.items().stream());

      // TODO: Figure out a better way to do paging here.  Currently, the server side is doing really inefficient
      //  round trips to the dynamodb.
      if (null != offset) {
        data = data.skip(offset);
      }

      if (null != limit) {
        data = data.limit(limit);
      }

      return _TableListResponse.<T>builder()
          .count(count)
          .data(data.map(document -> buildItem(entityClass, document)))
          .build();

    } catch (final SdkException cause) {
      throw new DbException(
          SimpleMessage.of(
              "could not list {} in the collection {}",
              pluralize(entityClass.getSimpleName()),
              collection.toString()
          ),
          cause
      );
    }
  }

  @Override
  public void terminate() {
    if (null != this.client) {
      this.client.close();
    }
  }

  @Override
  public void register(@Nonnull final Terminator terminator) {
    terminator.register(this, Terminator.Priority.LOW);
  }

  @Override
  public Logger log() {
    return LOG;
  }

  @Inject
    /* default */ void configure(@Nonnull final Serde serde) {
    this.serde = serde;
  }

  private void appendAncestralKeys(@Nonnull final TableKey collection, @Nonnull final EnhancedDocument.Builder document) {
    for (final var entityIdentifier : collection.entities()) {
      document.putString(
          CaseFormats.toCamelCase(entityIdentifier.entity().name()) + "Id",
          entityIdentifier.identifier()
      );
    }
  }

  private <InputT, OutputT extends InputT, IdentifierT> OutputT doCreate(
      @Nonnull final TableKey collection,
      @Nonnull final Class<OutputT> entityClass,
      @Nonnull final InputT item,
      @Nonnull final Function<InputT, IdentifierT> idProvider
  ) {
    final var now = Instant.now();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Build the enhanced document.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var builder = this.buildDocument(collection, item);

    // Auto-generate an id from a random UUID if and only if no natural identifier is given.
    final var identifier = idProvider.apply(item);
    if (identifier instanceof final Number n) {
      builder.putNumber("id", n);
    } else if (identifier instanceof final Boolean b) {
      builder.putBoolean("id", b);
    } else {
      builder.putString("id", identifier.toString());
    }

    final var id = identifier.toString();

    // Set the mutation timestamps.
    builder.putString("createdAt", now.toString());
    builder.putString("updatedAt", now.toString());
    builder.remove("deletedAt");

    // Set the partition and sort keys automatically
    builder.putString("pk", collection.toString());
    builder.putString("sk", _EntityIdentifier.builder()
        .entity(EntityName.fromClass(entityClass))
        .identifier(id)
        .build()
        .toString()
    );

    final var document = builder.build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var request =
        PutItemEnhancedRequest.builder(EnhancedDocument.class)
            .item(document)
            .conditionExpression(
                Expression.builder()
                    .expression("attribute_not_exists(pk) and attribute_not_exists(sk)")
                    .build()
            ).build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    try {
      table.putItem(request);
    } catch (final ConditionalCheckFailedException cause) {
      throw new ItemAlreadyExistsException(
          SimpleMessage.of(
              "could not create item {}, an item already exists with the id {} in the collection {}",
              entityClass.getSimpleName(),
              id,
              collection.toString()
          ),
          cause
      );
    } catch (final SdkException cause) {
      throw new DbException(
          SimpleMessage.of(
              "could not create {} in the collection {}",
              entityClass.getSimpleName(),
              collection.toString()
          ),
          cause
      );
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Deserialize the response.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    return this.buildItem(entityClass, document);
  }

  /**
   * Initializes the generic enhanced table that we will use for some of our DynamoDb operations.
   *
   * @return the enhanced document dynamodb table.
   */
  private DynamoDbTable<EnhancedDocument> buildTable() {
    return this.enhancedClient.table(
        config.table(),
        TableSchema.documentSchemaBuilder()
            .addIndexPartitionKey(TableMetadata.primaryIndexName(), "pk", AttributeValueType.S)
            .addIndexSortKey(TableMetadata.primaryIndexName(), "sk", AttributeValueType.S)
            .attributeConverterProviders(AttributeConverterProvider.defaultProvider())
            .build()
    );
  }

  private <T> EnhancedDocument.Builder buildDocument(@Nonnull final TableKey collection, @Nonnull final T item) {
    final var json = this.serde
        .serialize(
            item,
            SerializationContext.of().withIncludeEmpty(true)
        )
        .asString();

    final var document = EnhancedDocument.builder()
        .attributeConverterProviders(AttributeConverterProvider.defaultProvider())
        .json(json);

    appendAncestralKeys(collection, document);

    return document;
  }

  private <T> T buildItem(@Nonnull final Class<T> clazz, @Nonnull final EnhancedDocument enhancedDocument) {

    final var sanitized = EnhancedDocument.builder()
        .json(enhancedDocument.toJson())
        .remove("pk")
        .remove("sk")
        .build();

    final var json = sanitized.toJson();

    return this.serde.deserialize(
        new StringSerializedInput(json),
        clazz
    );
  }

}
