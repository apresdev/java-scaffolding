package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.util.English.pluralize;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.StreamSupport;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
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
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument.Builder;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
import software.amazon.awssdk.services.dynamodb.model.ReturnValuesOnConditionCheckFailure;
import software.amazon.awssdk.services.dynamodb.model.Select;

import dev.apres.scaffolding.cloud.aws.AwsConnector;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.ItemAlreadyExistsException;
import dev.apres.scaffolding.db.ItemNotFoundException;
import dev.apres.scaffolding.db.dynamodb.filters.FilterExpressionCompiler;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.TableListResponse;
import dev.apres.scaffolding.db.table._EntityIdentifier;
import dev.apres.scaffolding.db.table._TableListResponse;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.log.LogAware;
import dev.apres.scaffolding.log.Logs;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;

@SuppressWarnings
    (
      {
          "PMD.ExcessiveImports",
          "PMD.GuardLogStatement",
          "PMD.GodClass",
          "PMD.TooManyFields",
          "PMD.TooManyMethods"
      }
    )
    /* default */  class DynamoDbConnector implements TableDbConnector, Initializable, LogAware, AwsConnector<DynamoDbClientBuilder, DynamoDbClient> {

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
  public static final String SK = "sk";
  public static final String PK = "pk";
  public static final String DELETED_AT = "deletedAt";
  public static final String UPDATED_AT = "updatedAt";
  public static final String CREATED_AT = "createdAt";
  public static final String VERSION = "version";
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
   * The monitoring manager used to manage observability metrics.
   */
  @Nonnull
  private final MonitoringManager monitoringManager;

  /**
   * The rule engine containing all object level access controls.
   */
  @Nonnull
  private final RuleEngine<TableFacts, TableFilterDecision> filterEngine;

  /**
   * The rule engine containing all field level access controls.
   */
  @Nonnull
  private final RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine;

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

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Timers by operation (count and duration)
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  private Timer listCountTimer;
  private Timer listQueryTimer;
  private Timer createTimer;
  private Timer retrieveTimer;
  private Timer updateTimer;
  private Timer deleteTimer;

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Failures by operation
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  private Counter listCountFailures;
  private Counter listQueryFailures;
  private Counter createFailures;
  private Counter retrieveFailures;
  private Counter updateFailures;
  private Counter deleteFailures;

  /**
   * Creates an instance of a DynamoDbConnector.
   *
   * @param config The configuration used to control which DynamoDB table to connect to.
   * @param monitoringManager The monitoring manager used to manage observability metrics.
   * @param filterEngine The rule engine containing all object level access controls.
   * @param fieldAccessEngine The rule engine containing all field level access controls.
   */
  /* default */ DynamoDbConnector(
      @Nonnull final DynamoDbConfig config,
      @Nonnull final MonitoringManager monitoringManager,
      @Nonnull final RuleEngine<TableFacts, TableFilterDecision> filterEngine,
      @Nonnull final RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine
  ) {
    this.config = config;
    this.monitoringManager = monitoringManager;
    this.filterEngine = filterEngine;
    this.fieldAccessEngine = fieldAccessEngine;
  }

  @Override
  public void init() {

    // Build the client.
    this.client = buildAwsClient(this.config, DynamoDbClient.builder());

    // Also build the enhanced client.
    this.enhancedClient = DynamoDbEnhancedClient.builder()
        .dynamoDbClient(this.client)
        .extensions(
            // Ensures all entities are versioned.
            new DynamoDbVersionExtension(),
            // Adds condition expressions to prevent writes to unauthorized entities.
            new DynamoDbFilterExtension(this.config.name(), this.filterEngine),
            // Prevents users from accessing fields they are not permitted to access.
            new DynamoDbFieldAccessExtension(this.config.name(), this.fieldAccessEngine)
        )
        .build();

    this.table = this.buildTable();

    configureMetrics();
  }

  @Override
  public <InputT extends PropertyBasedObject<InputT>, IdentifierT, OutputT extends Createable> OutputT create(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item,
      @Nonnull final Function<InputT, IdentifierT> idProvider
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
        idProvider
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

    final var itemId = _EntityIdentifier.builder()
        .entity(EntityName.fromClass(entityClass))
        .identifier(identifier)
        .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute GetItem
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    try {

      //noinspection OptionalGetWithoutIsPresent
      final var filterExpression = this.applyFilters(
              collection,
              itemId.entity(),
              Expressions.attributeNotExists(DELETED_AT)
          )
          .get();

      final var request = QueryEnhancedRequest.builder()
          .queryConditional(
              QueryConditional
                  .keyEqualTo(
                      Key.builder()
                          .partitionValue(collection.toString())
                          .sortValue(itemId.toString())
                          .build()
                  )
          )
          .filterExpression(filterExpression)
          .build();

      final Supplier<EnhancedDocument> ddbOperation = () -> {
        final var document = Iterables.getFirst(table.query(request).items(), null);
        if (null == document) {
          this.retrieveFailures.increment();
          throw new ItemNotFoundException(
              SimpleMessage.of(
                  "could not retrieve item {}, an item the id {} in the collection {} does not exist",
                  entityClass.getSimpleName(),
                  identifier,
                  collection.toString()
              )
          );
        }

        return document;
      };

      final var document = this.retrieveTimer.wrap(ddbOperation).get();

      return this.buildItem(entityClass, document);

    } catch (final SdkException cause) {
      this.retrieveFailures.increment();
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
    builder.putString(UPDATED_AT, now.toString());
    builder.remove(DELETED_AT);

    // Set the partition and sort keys automatically
    builder.putString(PK, collection.toString());
    builder.putString(SK, _EntityIdentifier.builder()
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
      final Supplier<EnhancedDocument> ddbOperation = () -> table.updateItem(request);
      output = this.updateTimer.wrap(ddbOperation).get();
    } catch (final ConditionalCheckFailedException cause) {
      this.updateFailures.increment();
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
      this.updateFailures.increment();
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
      final var document = EnhancedDocument.builder()
          .putString("pk", collection.toString())
          .putString("sk", itemId.toString())
          .putString(DELETED_AT, now.toString())
          .build();

      final Runnable ddbOperation = () ->
          this.table.updateItemWithResponse(
              UpdateItemEnhancedRequest.builder(EnhancedDocument.class)
                  .item(document)
                  .conditionExpression(
                      Expression.builder()
                          .expression("attribute_exists(pk) and attribute_exists(sk) and attribute_not_exists(deletedAt)")
                          .build()
                  )
                  .build()
          );

      this.deleteTimer.wrap(ddbOperation).run();

    } catch (final ConditionalCheckFailedException cause) {
      this.deleteFailures.increment();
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
      this.deleteFailures.increment();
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
      this.updateFailures.increment();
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
    return list(entityClass, collection, null, limit, offset);
  }

  @Override
  public <T> TableListResponse<T> query(
      @Nonnull Class<T> entityClass,
      @Nonnull TableKey collection,
      @Nonnull ConditionalExpression filter,
      @Nullable Integer limit,
      @Nullable Integer offset
  ) {
    return list(entityClass, collection, filter, limit, offset);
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

  @Override
  public Status check() {
    try {
      var response = client.describeTable(DescribeTableRequest.builder()
                                              .tableName(config.table())
                                              .build());
      return new Status(
          getClass(),
          config.name(),
          config.table().equals(response.table().tableName())
      );
    } catch (SdkException e) {
      return new Status(
          getClass(),
          config.name(),
          false,
          Messages.format("Error describing DynamoDb table: '{}'", config.table()),
          e
      );
    }
  }

  @Inject
    /* default */ void configure(@Nonnull final Serde serde) {
    this.serde = serde;
  }

  @VisibleForTesting
  boolean isDeleted(@Nullable final Map<String, AttributeValue> item) {
    if (null == item) {
      return false;
    }

    final var attributeValue = item.get(DELETED_AT);
    if (null == attributeValue) {
      return false;
    }

    final var deletedAt = attributeValue.s();

    return null != deletedAt && !deletedAt.isEmpty();

  }

  @VisibleForTesting
  Optional<ConditionalExpression> filter(@Nonnull final TableKey collection, @Nonnull final EntityName entityName) {

    final var facts = TableFacts.from(this.config.name(), collection, entityName);
    final var decisions = this.filterEngine.execute(facts);

    if (decisions.isEmpty()) {
      return Optional.empty();
    }

    if (decisions.size() == 1) {
      return Optional.of(decisions.get(0).conditionalExpression());
    }

    return Optional.of(
        Expressions.and(
            decisions.stream()
                .map(TableFilterDecision::conditionalExpression)
                .toList()
        )
    );

  }

  private <T> TableListResponse<T> list(
      @Nonnull final Class<T> entityClass,
      @Nonnull final TableKey collection,
      @Nullable final ConditionalExpression filter,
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

    // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Count the number of items in the collection.
    // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var entityName = EntityName.fromClass(entityClass);
    final var prefix = EntityIdentifier.prefix(entityName);

    final var deletedAtNotExists = Expressions.attributeNotExists(DELETED_AT);

    //noinspection OptionalGetWithoutIsPresent
    final var filterExpression = this.applyFilters(
            collection,
            entityName,
            filter == null ? List.of(deletedAtNotExists)
                           : List.of(filter, deletedAtNotExists)
        )
        .get();

    final int count;

    try {
      final var expressionAttributeValues = Maps.<String, AttributeValue>newLinkedHashMap();
      expressionAttributeValues.put(":pk", AttributeValue.builder().s(collection.toString()).build());
      expressionAttributeValues.put(":sk", AttributeValue.builder().s(prefix).build());

      if (null != filterExpression.expressionValues()) {
        expressionAttributeValues.putAll(
            filterExpression.expressionValues()
        );
      }

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Prepare the count request.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final var countRequest = QueryRequest.builder()
          .tableName(this.config.table())
          .select(Select.COUNT)
          .keyConditionExpression("pk = :pk and begins_with(sk, :sk)")
          .expressionAttributeNames(
              Optional.ofNullable(filterExpression.expressionNames())
                  .orElse(Map.of())
          )
          .expressionAttributeValues(expressionAttributeValues)
          .filterExpression(filterExpression.expression())
          .build();

      final Supplier<Integer> countOp = () -> this.client.queryPaginator(countRequest)
          .stream()
          .map(QueryResponse::count)
          .reduce(0, Integer::sum);

      count = this.listCountTimer.wrap(countOp).get();

    } catch (final SdkException cause) {
      this.listCountFailures.increment();
      throw new DbException(
          SimpleMessage.of(
              "could not list {} in the collection {}",
              pluralize(entityClass.getSimpleName()),
              collection.toString()
          ),
          cause
      );
    }

    try {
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
          .scanIndexForward(true)
          .filterExpression(filterExpression)
          .build();

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Execute the query.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final Supplier<PageIterable<EnhancedDocument>> queryOp = () -> table.query(request);
      final var results = this.listQueryTimer.wrap(queryOp).get();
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
      this.listQueryFailures.increment();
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

  private Optional<Expression> applyFilters(
      @Nonnull final TableKey collection,
      @Nonnull final EntityName entityName,
      @Nonnull final ConditionalExpression expression
  ) {
    return applyFilters(collection, entityName, List.of(expression));
  }

  private Optional<Expression> applyFilters(
      @Nonnull final TableKey collection,
      @Nonnull final EntityName entityName,
      @Nonnull final Iterable<? extends ConditionalExpression> expressions
  ) {

    // First add all hard coded conditionals
    final List<ConditionalExpression> result = Lists.newArrayList(expressions);

    // Next, add all run time conditionals.
    this.filter(collection, entityName).ifPresent(result::add);

    // If there are no conditionals, then return an empty optional.
    if (result.isEmpty()) {
      return Optional.empty();
    }

    // Otherwise return an optional of either the single conditional, or all conditionals "AND"ed together.
    return Optional.of(
        FilterExpressionCompiler.compile(
            result.size() == 1
            ? result.get(0)
            : Expressions.and(result)
        )
    );
  }

  private void appendAncestralKeys(@Nonnull final TableKey collection, @Nonnull final EnhancedDocument.Builder document) {
    for (final var entityIdentifier : collection.entities()) {
      document.putString(
          CaseFormats.toCamelCase(entityIdentifier.entity().name()) + "Id",
          entityIdentifier.identifier()
      );
    }
  }

  private <InputT, OutputT, IdentifierT> OutputT doCreate(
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
    final var identifier = generateIdentifier(item, idProvider, builder);

    final var id = identifier.toString();

    // Set the mutation timestamps.
    builder.putString(CREATED_AT, now.toString());
    builder.putString(UPDATED_AT, now.toString());
    builder.remove(DELETED_AT);

    // Set the partition and sort keys automatically
    builder.putString(PK, collection.toString());
    builder.putString(SK, _EntityIdentifier.builder()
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
            .returnValuesOnConditionCheckFailure(ReturnValuesOnConditionCheckFailure.ALL_OLD)
            .conditionExpression(
                Expression.builder()
                    .expression("attribute_not_exists(pk) and attribute_not_exists(sk)")
                    .build()
            ).build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    try {

      // Try to create the item. If we get a conditional check fail it is because an item already exists; however, it could have been soft-deleted.
      // As such we should check and "undelete" the item (which continues the version history).
      try {
        this.createTimer.wrap(() -> table.putItem(request)).run();
      } catch (final ConditionalCheckFailedException cause) {

        // Check if it was soft-deleted.
        if (isDeleted(cause.item())) {

          // If so, then undelete the item.
          return undelete(
              collection,
              entityClass,
              item,
              // Re-use the supplied identifier.  This guards against non-idempotent idProviders.
              entity -> identifier,
              // Pass the current version.  This ensures that we continue re-using the same item and guards against concurrent undeletes.
              Optional.ofNullable(cause.item().get(VERSION))
                  .map(AttributeValue::n)
                  .map(Integer::parseInt)
                  .orElse(1)
          );
        } else {
          this.createFailures.increment();

          throw new ItemAlreadyExistsException(
              SimpleMessage.of(
                  "could not create item {}, an item already exists with the id {} in the collection {}",
                  entityClass.getSimpleName(),
                  id,
                  collection.toString()
              ),
              cause
          );
        }
      }

    } catch (final ConditionalCheckFailedException cause) {
      this.createFailures.increment();

      // This is a race condition for undelete.  Two users attempt to create a previously deleted item at the same time.  Both fail the first check
      // since a soft-deleted item exists in the table.  Both users attempt to undelete the item.  The first caller wins, the second caller fails
      // the version check.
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
      this.createFailures.increment();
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

  @SuppressWarnings("CPD-START")
  private <InputT, OutputT extends InputT, IdentifierT> OutputT undelete(
      @Nonnull final TableKey collection,
      @Nonnull final Class<OutputT> entityClass,
      @Nonnull final InputT item,
      @Nonnull final Function<InputT, IdentifierT> idProvider,
      final int version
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
    builder.putNumber(VERSION, version);
    builder.putString(CREATED_AT, now.toString());
    builder.putString(UPDATED_AT, now.toString());
    builder.remove(DELETED_AT);

    // Set the partition and sort keys automatically
    builder.putString(PK, collection.toString());
    builder.putString(SK, _EntityIdentifier.builder()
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
            .returnValuesOnConditionCheckFailure(ReturnValuesOnConditionCheckFailure.ALL_OLD)
            .conditionExpression(
                Expression.builder()
                    .expression(
                        // The item must exists, and it must be soft-deleted.
                        Messages.format(
                            "attribute_exists({}) and attribute_exists({}) and attribute_exists({})",
                            PK, SK, DELETED_AT
                        )
                    )
                    .build()
            ).build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Execute the request
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    this.createTimer.wrap(() -> table.putItem(request)).run();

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
            .addIndexPartitionKey(TableMetadata.primaryIndexName(), PK, AttributeValueType.S)
            .addIndexSortKey(TableMetadata.primaryIndexName(), SK, AttributeValueType.S)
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
        .remove(PK)
        .remove(SK)
        .build();

    final var json = sanitized.toJson();

    return this.serde.deserialize(
        new StringSerializedInput(json),
        clazz
    );
  }

  /**
   * Configures all metrics used by the connector.
   */
  private void configureMetrics() {
    this.listCountTimer = operationTimer("list.count");
    this.listQueryTimer = operationTimer("list.query");
    this.createTimer = operationTimer("create");
    this.retrieveTimer = operationTimer("retrieve");
    this.updateTimer = operationTimer("update");
    this.deleteTimer = operationTimer("delete");

    this.listCountFailures = operationFailures("list.count");
    this.listQueryFailures = operationFailures("list.query");
    this.createFailures = operationFailures("create");
    this.retrieveFailures = operationFailures("retrieve");
    this.updateFailures = operationFailures("update");
    this.deleteFailures = operationFailures("delete");
  }

  private Timer operationTimer(
      @Nonnull final String operation
  ) {
    return monitoringManager.registry()
        .timer(
            "dynamodb.requests",
            "db", this.config.name(),
            "operation", operation
        );
  }

  private Counter operationFailures(
      @Nonnull final String operation
  ) {
    return monitoringManager.registry()
        .counter(
            "dynamodb.request.failures",
            "db", this.config.name(),
            "operation", operation
        );
  }

  @VisibleForTesting
  @Nonnull
  static <InputT, IdentifierT> IdentifierT generateIdentifier(
      final @Nonnull InputT item,
      final @Nonnull Function<InputT, IdentifierT> idProvider,
      final Builder builder
  ) {
    final var identifier = idProvider.apply(item);
    if (identifier instanceof final Number n) {
      builder.putNumber("id", n);
    } else if (identifier instanceof final Boolean b) {
      builder.putBoolean("id", b);
    } else {
      builder.putString("id", identifier.toString());
    }
    return identifier;
  }

}
