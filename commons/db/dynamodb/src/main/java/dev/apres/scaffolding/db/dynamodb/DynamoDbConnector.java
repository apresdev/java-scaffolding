package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.util.English.pluralize;
import static java.util.Map.entry;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import com.google.common.annotations.VisibleForTesting;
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
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.ExecuteStatementRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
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
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.MutableEntity;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.util.Check;

// The majority of imports are from the DynamoDB client libraries.  Not much we can do about this.
@SuppressWarnings("PMD.ExcessiveImports")
    /* default */  class DynamoDbConnector implements TableDbConnector, Initializable {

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
  /* default */ DynamoDbConnector(@Nonnull DynamoDbConfig config) {
    this.config = config;
  }

  @Override
  public void init() {
    // Configure an instance of the standard DynamoDbClient.
    final DynamoDbClientBuilder builder = DynamoDbClient.builder()
        .region(Region.of(this.config.region()));

    // Initialize the endpoint.
    // This is mostly used for testing purposes.
    if (this.config.endpoint().isPresent()) {
      builder.endpointOverride(
          URI.create(this.config.endpoint().get())
      );
    }

    // Initialize the credential provider.
    // This is mostly used for testing purposes.
    if (this.config.accessKey().isPresent() && this.config.secretKey().isPresent()) {
      builder.credentialsProvider(
          StaticCredentialsProvider.create(
              AwsBasicCredentials.create(
                  this.config.accessKey().get(),
                  this.config.secretKey().get()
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
  public <InputT, OutputT extends InputT> OutputT create(
      @Nonnull Class<OutputT> outputClass,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item
  ) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(outputClass, ARGUMENT_OUTPUT_CLASS);
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(inputClass, ARGUMENT_INPUT_CLASS);
    Check.notNull(item, ARGUMENT_ITEM);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Invoke the "create" action.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    return this.doCreate(
        collection,
        outputClass,
        item,
        input -> {
          if (input instanceof Identifiable<?> identifiable) {
            return identifiable.id();
          } else {
            return UUID.randomUUID().toString();
          }
        }
    );
  }

  @Override
  public <T extends MutableEntity> T retrieve(
      @Nonnull Class<T> entityClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection
  ) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute GetItem
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    try {
      final EnhancedDocument document = table.getItem(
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
      );

      T item = null;
      if (null != document) {
        item = this.buildItem(entityClass, document);
      }

      if (null == item || null != item.deletedAt()) {
        throw new ItemNotFoundException(
            SimpleMessage.of(
                "could not retrieve item {}, an item the id {} in the collection {} does not exist",
                entityClass.getSimpleName(),
                identifier,
                collection.toString()
            )
        );
      }

      return item;
    } catch (SdkException cause) {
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
  public <InputT, OutputT extends InputT> OutputT update(
      @Nonnull Class<OutputT> entityClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item
  ) {
    final Instant now = Instant.now();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);
    Check.notNull(item, ARGUMENT_ITEM);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Build the enhanced document.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final EnhancedDocument.Builder builder = this.buildDocument(item);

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

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final EnhancedDocument document = builder.build();
    final UpdateItemEnhancedRequest<EnhancedDocument> request =
        UpdateItemEnhancedRequest.builder(EnhancedDocument.class)
            .item(document)
            .conditionExpression(
                Expression.builder()
                    .expression("attribute_exists(pk) and attribute_exists(sk)")
                    .build()
            ).build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    EnhancedDocument output;
    try {
      output = table.updateItem(request);
    } catch (ConditionalCheckFailedException cause) {
      throw new ItemNotFoundException(
          SimpleMessage.of(
              "could not update {}, an item the id {} in the collection {} does not exist",
              entityClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          cause
      );
    } catch (SdkException cause) {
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
  public <T extends MutableEntity> void delete(
      @Nonnull Class<T> entityClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection
  ) {
    final Instant now = Instant.now();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);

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
    } catch (ConditionalCheckFailedException cause) {
      throw new ItemNotFoundException(
          SimpleMessage.of(
              "could not update item {}, an item the id {} in the collection {} does not exist",
              entityClass.getSimpleName(),
              identifier,
              collection.toString()
          ),
          cause
      );
    } catch (SdkException cause) {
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
  public <InputT, OutputT extends InputT> OutputT upsert(
      @Nonnull Class<OutputT> outputClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item
  ) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(outputClass, ARGUMENT_OUTPUT_CLASS);
    Check.notEmpty(identifier, ARGUMENT_IDENTIFIER);
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(inputClass, ARGUMENT_INPUT_CLASS);
    Check.notNull(item, ARGUMENT_ITEM);

    // TODO: Can I make this a single round trip? The difficulty is that I want to set the createdAt if and only if the item does not exist.
    //  I'm not sure how to do that yet in a putItem request...
    try {
      return this.doCreate(collection, outputClass, item, input -> identifier);
    } catch (ItemAlreadyExistsException e) {
      return this.update(outputClass, identifier, collection, inputClass, item);
    } catch (DbException e) {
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
  public <T extends MutableEntity> TableListResponse<T> list(
      @Nonnull Class<T> entityClass,
      @Nonnull TableKey collection,
      @Nullable Integer limit,
      @Nullable Integer offset
  ) {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Pre-Conditions
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Check.notNull(collection, ARGUMENT_COLLECTION);
    Check.notNull(entityClass, ARGUMENT_ENTITY_CLASS);

    try {

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Count the number of items in the collection.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final String prefix = EntityIdentifier.prefix(EntityName.fromClass(entityClass));
      final String deletedAtNotExists = "attribute_not_exists(deletedAt)";

      final QueryRequest countRequest = QueryRequest.builder()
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

      final QueryResponse countResponse = this.client.query(countRequest);
      final int count = countResponse.count();

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Prepare the query request.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final QueryEnhancedRequest request = QueryEnhancedRequest.builder()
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
      final PageIterable<EnhancedDocument> results = table.query(request);
      Stream<EnhancedDocument> data = StreamSupport.stream(results.spliterator(), false)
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

    } catch (SdkException cause) {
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
  public void register(@Nonnull Terminator terminator) {
    terminator.register(this, Terminator.Priority.LOW);
  }

  @Inject
    /* default */ void configure(@Nonnull final Serde serde) {
    this.serde = serde;
  }

  private <InputT, OutputT extends InputT, IdentifierT> OutputT doCreate(
      @Nonnull TableKey collection,
      @Nonnull Class<OutputT> entityClass,
      @Nonnull InputT item,
      @Nonnull Function<InputT, IdentifierT> idProvider
  ) {
    final Instant now = Instant.now();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Build the enhanced document.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final EnhancedDocument.Builder builder = this.buildDocument(item);

    // Auto-generate an id from a random UUID if and only if no natural identifier is given.
    final IdentifierT identifier = idProvider.apply(item);
    if (identifier instanceof Number n) {
      builder.putNumber("id", n);
    } else if (identifier instanceof Boolean b) {
      builder.putBoolean("id", b);
    } else {
      builder.putString("id", identifier.toString());
    }

    final String id = identifier.toString();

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

    final EnhancedDocument document = builder.build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Prepare the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final PutItemEnhancedRequest<EnhancedDocument> request =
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
    } catch (ConditionalCheckFailedException cause) {
      throw new ItemAlreadyExistsException(
          SimpleMessage.of(
              "could not create item {}, an item already exists with the id {} in the collection {}",
              entityClass.getSimpleName(),
              id,
              collection.toString()
          ),
          cause
      );
    } catch (SdkException cause) {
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

  private <T> EnhancedDocument.Builder buildDocument(@Nonnull final T item) {
    final String json = this.serde.serialize(item).asString();

    return EnhancedDocument.builder()
        .attributeConverterProviders(AttributeConverterProvider.defaultProvider())
        .json(json);
  }

  private <T> T buildItem(@Nonnull final Class<T> clazz, @Nonnull final EnhancedDocument enhancedDocument) {

    final EnhancedDocument sanitized = EnhancedDocument.builder()
        .json(enhancedDocument.toJson())
        .remove("pk")
        .remove("sk")
        .build();

    final String json = sanitized.toJson();

    return this.serde.deserialize(
        new StringSerializedInput(json),
        clazz
    );
  }

}
