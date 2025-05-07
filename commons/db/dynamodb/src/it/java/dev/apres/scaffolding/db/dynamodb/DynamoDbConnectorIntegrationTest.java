package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.monitoring.MonitoringManagerSubject.monitoringManagers;
import static dev.apres.scaffolding.test.TestHelper.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.inject.Singleton;

import com.google.common.truth.Subject;
import com.google.common.truth.Truth;
import dagger.Component;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverterProvider;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.enhanced.dynamodb.TableMetadata;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.ItemAlreadyExistsException;
import dev.apres.scaffolding.db.ItemNotFoundException;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.TableListResponse;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.monitoring.TimerSubject;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.simple.SimpleRuleEngineProvider;
import dev.apres.scaffolding.rule.simple.SimpleRuleModule;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.testing.containers.LocalStackExtension;

@SuppressWarnings({ "PMD.CouplingBetweenObjects" })
class DynamoDbConnectorIntegrationTest extends BaseTest implements TestWithJacksonPolymorphism {

  static final String TABLE_UNDER_TEST = "myTestTable";
  static final CreateTableRequest CREATE_TABLE_REQUEST = CreateTableRequest.builder()
      .tableName(TABLE_UNDER_TEST)
      .attributeDefinitions(
          AttributeDefinition.builder()
              .attributeName("pk")
              .attributeType(ScalarAttributeType.S)
              .build(),
          AttributeDefinition.builder()
              .attributeName("sk")
              .attributeType(ScalarAttributeType.S)
              .build()
      )
      .keySchema(
          KeySchemaElement.builder()
              .attributeName("pk")
              .keyType(KeyType.HASH)
              .build(),
          KeySchemaElement.builder()
              .attributeName("sk")
              .keyType(KeyType.RANGE)
              .build()

      )
      .provisionedThroughput(ProvisionedThroughput.builder()
                                 .readCapacityUnits(10L)
                                 .writeCapacityUnits(10L)
                                 .build()
      )
      .build();

  @RegisterExtension
  static final LocalStackExtension localstack = LocalStackExtension.builder()
      .withDynamoDbTable(CREATE_TABLE_REQUEST)
      .build();

  DynamoDbConnector connector;
  DynamoDbConfig config;

  @Mock
  Terminator terminator;

  TestComponent testComponent;

  SimpleMeterRegistry meterRegistry;

  @Mock
  MonitoringManager monitoringManager;

  protected TestComponent testComponent() {
    return DaggerDynamoDbConnectorIntegrationTest_TestComponent.create();
  }

  @BeforeEach
  void setupTest() {

    AuthContext.get().clear();

    meterRegistry = new SimpleMeterRegistry();
    doReturn(meterRegistry).when(monitoringManager).registry();

    testComponent = testComponent();

    // Configure DynamoDB to connect to localstack.
    config = _DynamoDbConfig.builder()
        .endpoint(localstack.endpoint().toString())
        .accessKey(localstack.accessKey())
        .secretKey(localstack.secretKey())
        .region(localstack.region())
        .name("myTestDataSource")
        .table(TABLE_UNDER_TEST)
        .build();

    // Create the connector.
    connector = new DynamoDbConnector(config, monitoringManager, RuleEngine.empty(), RuleEngine.empty());
    connector.configure(testComponent.jsonSerde());

    // Test termination prior to initialization.
    connector.terminate();

    // Initialize the connector.
    connector.init();
  }

  @AfterEach
  void tearDownTest() {
    //        localstack.stop();
    //        localstack.close();

    // Test termination after initialization.
    connector.terminate();

    // Test double termination.
    connector.terminate();
  }

  /**
   * Tests building the dynamodb connection without the custom endpoint and custom keys.
   */
  @Test
  void testBuildWithoutLocalStack() {
    assertDoesNotThrow(() -> {
      final var dynamoDbConnector = new DynamoDbConnector(
          _DynamoDbConfig.builder()
              .name("testBuildWithoutLocalStack")
              .table("testBuildWithoutLocalStackTable")
              .region("us-east-1")
              .build(),
          monitoringManager,
          RuleEngine.empty(),
          RuleEngine.empty()
      );

      dynamoDbConnector.init();
    });
  }

  @Test
  void testCreateWithAutoGeneratedIdentifier() {
    final var collection = TableKey.parse("tenant:testCreateWithAutoGeneratedIdentifier");
    final TestPhoneNumberInput input = _TestPhoneNumberInput.builder().phone("555-555-5555").build();

    final var output = connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input, TableDbConnector::defaultIdentifier);

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.id()).isNotNull();
    assertDoesNotThrow(
        () -> UUID.fromString(output.id()),
        "Generated ids should be UUIDs"
    );
    Truth.assertWithMessage("Generated UUIDs should be random UUIDs")
        .that(UUID.fromString(output.id()).version())
        .isEqualTo(4);

    Truth.assertThat(output.phone()).isNotNull();
    Truth.assertThat(output.phone()).isNotEmpty();
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestPhoneNumber.class, output.id()).toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isNotNull(),
        item -> item.getString("id").isEqualTo(output.id()),
        item -> item.getString("phone").isEqualTo("555-555-5555"),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );
  }

  @Test
  void testCreateWithNaturalIdentifier() {
    final var collection = TableKey.parse("tenant:testCreateWithNaturalIdentifier");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testCreateWithNaturalIdentifier")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    final var output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.id()).isNotNull();
    Truth.assertThat(output.id()).isEqualTo("testCreateWithNaturalIdentifier");
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestCustomer.class, "testCreateWithNaturalIdentifier").toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testCreateWithNaturalIdentifier"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );

  }

  @Test
  void testCreateWithNaturalNumberIdentifier() {
    final var collection = TableKey.parse("tenant:testCreateWithNaturalIdentifier");
    final TestNumberIdentifierInput input = _TestNumberIdentifierInput.builder()
        .id(16_548)
        .build();

    final var output = connector.create(
        TestNumberIdentifier.class,
        collection,
        TestNumberIdentifierInput.class,
        input,
        TableDbConnector::defaultIdentifier
    );

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.id()).isNotNull();
    Truth.assertThat(output.id()).isEqualTo(16_548);
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestNumberIdentifier.class, output.id().toString()).toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getInteger("id").isEqualTo(16_548),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );
  }

  @Test
  void testCreateWithNaturalBooleanIdentifier() {
    final var collection = TableKey.parse("tenant:testCreateWithNaturalIdentifier");
    final TestBooleanIdentifierInput input = _TestBooleanIdentifierInput.builder()
        .id(true)
        .build();

    final var output = connector.create(
        TestBooleanIdentifier.class,
        collection,
        TestBooleanIdentifierInput.class,
        input,
        TableDbConnector::defaultIdentifier
    );

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.id()).isNotNull();
    Truth.assertThat(output.id()).isEqualTo(true);
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestBooleanIdentifier.class, output.id().toString()).toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getBoolean("id").isEqualTo(true),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );

  }

  @Test
  void testRetrieve() {
    final var collection = TableKey.parse("tenant:testRetrieve");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testRetrieve")
        .email("user@retrieve.com")
        .name("retrieve")
        .regDate(ZonedDateTime.now())
        .build();

    final var created = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);

    assertSuccessMetrics("create");

    Truth.assertThat(created).isNotNull();
    Truth.assertThat(created.email()).isNotNull();
    Truth.assertThat(created.createdAt()).isNotNull();
    Truth.assertThat(created.updatedAt()).isNotNull();
    Truth.assertThat(created.updatedAt()).isEqualTo(created.createdAt());
    Truth.assertThat(created.deletedAt()).isNull();

    final var retrieved = connector.retrieve(TestCustomer.class, created.id(), collection);

    assertSuccessMetrics("retrieve");

    Truth.assertThat(retrieved).isNotNull();
    Truth.assertThat(retrieved.email()).isEqualTo(created.email());
    Truth.assertThat(retrieved.email()).isEqualTo(created.email());
    Truth.assertThat(retrieved.name()).isEqualTo(created.name());
    Truth.assertThat(retrieved.regDate()).isEqualTo(created.regDate());
    Truth.assertThat(retrieved.createdAt()).isEqualTo(created.createdAt());
    Truth.assertThat(retrieved.updatedAt()).isEqualTo(created.updatedAt());
    Truth.assertThat(retrieved.deletedAt()).isEqualTo(created.deletedAt());
  }

  @Test
  void testUpdate() {
    final var collection = TableKey.parse("tenant:testUpdate");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testUpdate")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .items(List.of("first", "second", "third"))
        .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // First create the record.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.email()).isNotNull();
    Truth.assertThat(output.items()).hasSize(3);
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestCustomer.class, "testUpdate").toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testUpdate"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getList("items", EnhancedType.of(String.class)).hasSize(3),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Next, update the record.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var updateInput = _TestCustomerInput.builder()
        .id(input.id())
        .name("")
        .items(List.of())
        .regDate(input.regDate())
        .build();

    final var output2 = connector.update(TestCustomer.class, output.id(), collection, TestCustomerInput.class, updateInput);

    assertSuccessMetrics("update");

    Truth.assertThat(output2).isNotNull();
    Truth.assertWithMessage("empty strings should be replaced")
        .that(output2.name()).isEqualTo("");

    Truth.assertWithMessage("missing strings should be removed")
        .that(output2.email()).isNull();

    Truth.assertWithMessage("empty lists should be replaced")
        .that(output2.items()).isEmpty();

    Truth.assertThat(output2.createdAt()).isNotNull();
    Truth.assertThat(output2.updatedAt()).isNotNull();
    Truth.assertThat(output2.updatedAt()).isNotEqualTo(output2.createdAt());
    Truth.assertThat(output2.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table with the updated fields.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testUpdate"),
        item -> item.getString("email").isNull(),
        item -> item.getString("name").isEqualTo(""),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getList("items", EnhancedType.of(String.class)).isEmpty(),
        item -> item.getString("createdAt").isEqualTo(output2.createdAt().toString()),
        item -> item.getString("updatedAt").isEqualTo(output2.updatedAt().toString()),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(2)
    );

  }

  @Test
  void testDelete() {
    final var collection = TableKey.parse("tenant:testDelete");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testDelete")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    final var output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.email()).isNotNull();
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestCustomer.class, "testDelete").toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testDelete"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );

    connector.delete(TestCustomer.class, output.id(), collection);

    assertSuccessMetrics("delete");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually still is a record in the DynamoDB table, however, now the deletedAt has been set.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testDelete"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNotNull(),
        item -> item.getInteger("version").isEqualTo(2)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure we can no longer find the soft-deleted record.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertThrows(
        ItemNotFoundException.class,
        () -> connector.retrieve(TestCustomer.class, output.id(), collection)
    );

    assertThrows(
        ItemNotFoundException.class,
        () -> connector.delete(TestCustomer.class, output.id(), collection)
    );
  }

  @Test
  void testUndelete() {
    final var collection = TableKey.parse("tenant:testUndelete");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testDelete")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    final var output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.email()).isNotNull();
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestCustomer.class, "testDelete").toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testDelete"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );

    connector.delete(TestCustomer.class, output.id(), collection);

    assertSuccessMetrics("delete");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually still is a record in the DynamoDB table, however, now the deletedAt has been set.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testDelete"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNotNull(),
        item -> item.getInteger("version").isEqualTo(2)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure we can no longer find the soft-deleted record.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertThrows(
        ItemNotFoundException.class,
        () -> connector.retrieve(TestCustomer.class, output.id(), collection)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Re-create the record.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var reCreated = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);

    Truth.assertThat(reCreated).isNotNull();
    Truth.assertThat(reCreated.email()).isNotNull();
    Truth.assertThat(reCreated.createdAt()).isNotNull();
    Truth.assertThat(reCreated.updatedAt()).isNotNull();
    Truth.assertThat(reCreated.updatedAt()).isEqualTo(reCreated.createdAt());
    Truth.assertThat(reCreated.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there the record was in the DynamoDB table, however, now the deletedAt has null and the version number continues from where it left off.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testDelete"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(3)
    );

  }

  @Test
  void testList() {
    final var collection = TableKey.parse("tenant:testList");

    IntStream.rangeClosed(1, 5).forEach((i) -> {
      final TestCustomerInput input = _TestCustomerInput.builder()
          .id("customer" + i)
          .name("customer" + i)
          .email("customer." + i + ".list.com")
          .regDate(ZonedDateTime.now())
          .build();

      connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);
    });

    IntStream.rangeClosed(1, 9).forEach((i) -> {
      final TestPhoneNumberInput input = _TestPhoneNumberInput.builder()
          .phone(
              Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(4)
          )
          .build();

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input, TableDbConnector::defaultIdentifier);
    });

    final var listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);
    final var phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(9);

    assertSuccessMetrics("list.count");
    assertSuccessMetrics("list.query");

    final var listCustomerResult = connector.list(TestCustomer.class, collection, null, null);
    Truth.assertThat(listCustomerResult.count()).isEqualTo(5);
    final var customerItems = listCustomerResult.data().toList();
    Truth.assertThat(customerItems).hasSize(5);
  }

  @Test
  void testListWithOneMbScanLimitReached() {
    final var collection = TableKey.parse("tenant:testList");

    // 50 customers * 100 items * ~700 bytes = at least 3.5MB of data
    IntStream.rangeClosed(1, 50).forEach((i) -> {
      final TestCustomerInput input = _TestCustomerInput.builder()
          .id("large-customer" + i)
          .name("large-customer" + i)
          .email("customer." + i + ".list.com")
          .addAllItems(
              IntStream.range(1, 100)
                  .mapToObj(j -> ("abc" + i + '-' + j + '-').repeat(100))
                  .collect(Collectors.toList())
          )
          .regDate(ZonedDateTime.now())
          .build();

      connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);
    });

    final var listCustomerResult = connector.query(
        TestCustomer.class,
        collection,
        Expressions.startsWith(Expressions.attribute("name"), "large-customer"),
        5,
        null
    );
    Truth.assertThat(listCustomerResult.count()).isEqualTo(50);
    final var customerItems = listCustomerResult.data().toList();
    Truth.assertThat(customerItems).hasSize(5);

    assertSuccessMetrics("list.count");
    assertSuccessMetrics("list.query");

  }

  @Test
  void testListWithLimit() {
    final var collection = TableKey.parse("tenant:testListWithLimit");
    final Integer limit = 3;

    IntStream.rangeClosed(1, 9).forEach((i) -> {
      final TestPhoneNumberInput input = _TestPhoneNumberInput.builder()
          .phone(
              Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(4)
          )
          .build();

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input, TableDbConnector::defaultIdentifier);
    });

    final var listPhoneResult = connector.list(TestPhoneNumber.class, collection, limit, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);
    final var phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(3);

    assertSuccessMetrics("list.count");
    assertSuccessMetrics("list.query");

  }

  @Test
  void testListWithOffset() {
    final var collection = TableKey.parse("tenant:testListWithOffset");
    final Integer offset = 5;

    IntStream.rangeClosed(1, 9).forEach((i) -> {
      final TestPhoneNumberInput input = _TestPhoneNumberInput.builder()
          .phone(
              Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(4)
          )
          .build();

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input, TableDbConnector::defaultIdentifier);
    });

    final var listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, offset);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);
    final var phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(4);

    assertSuccessMetrics("list.count");
    assertSuccessMetrics("list.query");

  }

  @Test
  void testListWithSoftDelete() {
    final var collection = TableKey.parse("tenant:testListWithSoftDelete");

    IntStream.rangeClosed(1, 9).forEach((i) -> {
      final TestPhoneNumberInput input = _TestPhoneNumberInput.builder()
          .phone(
              Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(3)
              + "-"
              + Integer.toString(i).repeat(4)
          )
          .build();

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input, TableDbConnector::defaultIdentifier);
    });

    List<TestPhoneNumber> phoneItems;
    TableListResponse<TestPhoneNumber> listPhoneResult;

    listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);

    phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(9);

    assertSuccessMetrics("list.count");
    assertSuccessMetrics("list.query");

    // Delete the first item and last item
    connector.delete(TestPhoneNumber.class, phoneItems.get(0).id(), collection);
    assertMetrics("delete", 1, 0);
    connector.delete(TestPhoneNumber.class, phoneItems.get(8).id(), collection);
    assertMetrics("delete", 2, 0);

    // There should now be two fewer items.
    listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(7);

    phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(7);

  }

  @Test
  void testListWithMoreThanOneHundredInOperands() {
    final var collection = TableKey.parse("tenant:testListIn");

    // 50 customers * 100 items * ~700 bytes = at least 3.5MB of data
    IntStream.rangeClosed(1, 200).forEach((i) -> {
      final TestCustomerInput input = _TestCustomerInput.builder()
          .id("in-customer-" + i)
          .name("in-customer-" + i)
          .email("customer." + i + ".list.com")
          .addItem("a" + i)
          .regDate(ZonedDateTime.now())
          .build();

      connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);
    });

    final var values = IntStream.range(1, 200)
        .mapToObj(i -> "in-customer-" + i)
        .collect(Collectors.toList());
    final var listCustomerResult = connector.query(
        TestCustomer.class,
        collection,
        Expressions.in(Expressions.attribute("name"), values),
        5,
        null
    );
    Truth.assertThat(listCustomerResult.count()).isEqualTo(199);
    final var customerItems = listCustomerResult.data().toList();
    Truth.assertThat(customerItems).hasSize(5);

    assertSuccessMetrics("list.count");
    assertSuccessMetrics("list.query");

  }

  @Test
  void testUpsert() {
    final var collection = TableKey.parse("tenant:testUpsert");
    final TestPhoneNumberInput input = _TestPhoneNumberInput.builder()
        .phone("123-456-7890")
        .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure the item does not exist.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestPhoneNumber.class, "123").toString();

    DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey).isNull();
    assertThrows(ItemNotFoundException.class, () -> connector.retrieve(TestCustomer.class, "123", collection));

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Upsert to Create
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var fromCreate = connector.upsert(TestPhoneNumber.class, "123", collection, TestPhoneNumberInput.class, input);
    assertSuccessMetrics("create");

    Truth.assertThat(fromCreate).isNotNull();
    Truth.assertThat(fromCreate.id()).isNotNull();
    Truth.assertThat(fromCreate.id()).isEqualTo("123");
    Truth.assertThat(fromCreate.createdAt()).isNotNull();
    Truth.assertThat(fromCreate.updatedAt()).isNotNull();
    Truth.assertThat(fromCreate.updatedAt()).isEqualTo(fromCreate.createdAt());
    Truth.assertThat(fromCreate.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("123"),
        item -> item.getString("phone").isEqualTo("123-456-7890"),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(1)
    );

    // Ensure the item does exist.
    final var createRetrieved = connector.retrieve(TestPhoneNumber.class, "123", collection);

    Truth.assertThat(createRetrieved.phone()).isEqualTo("123-456-7890");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Upsert to Update
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final TestPhoneNumberInput upsert2 = _TestPhoneNumberInput.builder().from(createRetrieved)
        .phone("555-555-5555")
        .build();

    final var fromUpdate = connector.upsert(TestPhoneNumber.class, "123", collection, TestPhoneNumberInput.class, upsert2);

    assertSuccessMetrics("update");

    Truth.assertThat(fromUpdate).isNotNull();
    Truth.assertThat(fromUpdate.id()).isNotNull();
    Truth.assertThat(fromUpdate.id()).isEqualTo("123");
    Truth.assertThat(fromUpdate.phone()).isEqualTo("555-555-5555");
    Truth.assertThat(fromUpdate.createdAt()).isNotNull();
    Truth.assertThat(fromUpdate.updatedAt()).isNotNull();
    Truth.assertThat(fromUpdate.updatedAt()).isNotEqualTo(fromCreate.createdAt());
    Truth.assertThat(fromUpdate.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table with the updated value
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("123"),
        item -> item.getString("phone").isEqualTo("555-555-5555"),
        item -> item.getString("createdAt").isEqualTo(fromUpdate.createdAt().toString()),
        item -> item.getString("updatedAt").isEqualTo(fromUpdate.updatedAt().toString()),
        item -> item.getString("deletedAt").isNull(),
        item -> item.getInteger("version").isEqualTo(2)
    );

    // Ensure the item does exist.
    final var updateRetrieved = connector.retrieve(TestPhoneNumber.class, "123", collection);

    Truth.assertThat(updateRetrieved.phone()).isEqualTo("555-555-5555");
  }

  // Failure Modes
  @Test
  void testFailureModeCreateExisting() {
    final var collection = TableKey.parse("tenant:testFailureModeCreateExisting");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testFailureModeCreateExisting")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    final var output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input, TableDbConnector::defaultIdentifier);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.email()).isNotNull();
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // This should fail
    final TestCustomerInput input2 = _TestCustomerInput.builder().from(output)
        .id("testFailureModeCreateExisting")
        .email("user2@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    assertThrows(
        ItemAlreadyExistsException.class,
        () -> connector.create(TestCustomer.class, collection, TestCustomerInput.class, input2, TableDbConnector::defaultIdentifier)
    );

    assertMetrics("create", 2, 1);

  }

  @Test
  void testFailureModeUpdateNonExisting() {
    final var collection = TableKey.parse("tenant:testFailureModeUpdateNonExisting");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .email("user@domain.com")
        .id("testFailureModeUpdateNonExisting")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    assertThrows(
        ItemNotFoundException.class,
        () -> connector.update(TestCustomer.class, input.id(), collection, TestCustomerInput.class, input)
    );

    assertFailureMetrics("update");
  }

  @Test
  void testFailureModeUpdateNonExistingInCurrentCollection() {
    final var collection1 = TableKey.parse("tenant:testFailureModeUpdateNonExistingInCurrentCollection1");
    final var collection2 = TableKey.parse("tenant:testFailureModeUpdateNonExistingInCurrentCollection2");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .email("user@domain.com")
        .id("testFailureModeUpdateNonExistingInCurrentCollection")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    // Create an item in the first collection.
    final TestCustomerInput output = connector.create(
        TestCustomer.class,
        collection1,
        TestCustomerInput.class,
        input,
        TableDbConnector::defaultIdentifier
    );

    // Attempt to update the item in the second collection, should fail.
    assertThrows(
        ItemNotFoundException.class,
        () -> connector.update(TestCustomer.class, output.id(), collection2, TestCustomerInput.class, output)
    );

    assertFailureMetrics("update");

  }

  @Test
  void testFailureModeDeleteNonExisting() {
    final var collection1 = TableKey.parse("tenant:testFailureModeDeleteNonExisting1");
    final var collection2 = TableKey.parse("tenant:testFailureModeDeleteNonExisting2");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testFailureModeDeleteNonExisting")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    // Create an item in the first collection.
    final TestCustomerInput output = connector.create(
        TestCustomer.class,
        collection1,
        TestCustomerInput.class,
        input,
        TableDbConnector::defaultIdentifier
    );

    // Attempt to update the item in the second collection, should fail.
    assertThrows(
        ItemNotFoundException.class,
        () -> connector.delete(TestCustomer.class, output.id(), collection2)
    );

    assertFailureMetrics("delete");

  }

  @Test
  void testFailureModeRetrieveUnknown() {
    final var collection = TableKey.parse("tenant:testFailureModeRetrieveUnknown");

    assertThrows(
        ItemNotFoundException.class,
        () -> connector.retrieve(TestCustomer.class, "testFailureModeRetrieveUnknown", collection)
    );

    assertFailureMetrics("retrieve");

  }

  @Test
  void testRegister() {
    connector.register(terminator);

    // Ensure the connector registers with the terminator, at LOW priority.
    verify(terminator, times(1)).register(connector, Priority.LOW);

  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("testFailureModeSdkExceptionArguments")
  void testFailureModeSdkException(
      @Nonnull final String name,
      @Nonnull final Consumer<DynamoDbConnector> test,
      @Nonnull final Message expectedMessage

  ) throws Exception {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Point the dynamoDb clients at an unresolvable uri
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var throwingClient = DynamoDbClient.builder()
        .region(Region.of(localstack.region()))
        .endpointOverride(localstack.endpoint())
        .build();

    final var throwingEnhancedClient = DynamoDbEnhancedClient.builder()
        .dynamoDbClient(throwingClient)
        .build();

    final var throwingTable = throwingEnhancedClient.table(
        "does-not-exist",
        TableSchema.documentSchemaBuilder()
            .addIndexPartitionKey(TableMetadata.primaryIndexName(), "pk", AttributeValueType.S)
            .addIndexSortKey(TableMetadata.primaryIndexName(), "sk", AttributeValueType.S)
            .attributeConverterProviders(AttributeConverterProvider.defaultProvider())
            .build()
    );

    setField(connector, DynamoDbClient.class, throwingClient);
    setField(connector, DynamoDbEnhancedClient.class, throwingEnhancedClient);
    setField(connector, DynamoDbTable.class, throwingTable);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Invoke the action and ensure that all SdkExceptions are caught and wrapped in a DbException.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var cause = assertThrows(DbException.class, () -> test.accept(connector));

    Truth.assertThat(cause).hasMessageThat().isEqualTo(expectedMessage.message());

    switch (name) {
      case "list":
        assertFailureMetrics("list.count");
        break;
      case "upsert":
        assertFailureMetrics("create");
        break;
      default:
        assertFailureMetrics(name);
        break;
    }
  }

  @Test
  void testListFilters() {
    final var collection = TableKey.parse("tenant:testListFilters");
    final var harness = new DynamoDbConnector(
        config,
        monitoringManager,
        testComponent.simpleRuleEngineProvider().provide(
            Set.of(
                new GuestCustomersCanOnlyViewSelf()
            )
        ),
        RuleEngine.empty()
    );
    harness.configure(testComponent.jsonSerde());
    harness.init();

    // Create a collection of customers.
    final var inputs = List.of(
        _TestComplexInput.builder()
            .name("John Smith")
            .owners(List.of("john", "foo"))
            .coordinates(_Coordinates.builder().longitude(1.0).latitude(1.0).build())
            .build(),
        _TestComplexInput.builder()
            .name("Jane Doe")
            .owners(List.of("jane", "bar"))
            .coordinates(_Coordinates.builder().longitude(2.0).latitude(2.0).build())
            .build(),
        _TestComplexInput.builder()
            .name("Mark Twain")
            .owners(List.of("mark", "foo"))
            .coordinates(_Coordinates.builder().longitude(3.0).latitude(3.0).build())
            .build(),
        _TestComplexInput.builder()
            .name("Art Vandelay")
            .owners(List.of("art", "bar"))
            .coordinates(_Coordinates.builder().longitude(4.0).latitude(4.0).build())
            .build()
    );

    final var outputs = inputs.stream().map(
            input -> harness.create(TestComplex.class, collection, TestComplexInput.class, input, TableDbConnector::defaultIdentifier)
        )
        .toList();

    outputs.forEach(
        input -> assertDoesNotThrow(
            () -> harness.retrieve(TestComplex.class, input.id(), collection)
        )
    );

    final var fullList = harness.list(TestComplex.class, collection, null, null);
    Truth.assertThat(fullList.count()).isEqualTo(inputs.size());

    final var testUser = "mark";

    AuthContext.get().user(testUser);
    AuthContext.get().group("guest");

    // Test list.
    final var redactedList = harness.list(TestComplex.class, collection, null, null);
    Truth.assertThat(redactedList.count()).isEqualTo(1);

    final var output = redactedList.data().toList().get(0);
    Truth.assertThat(output.name()).isEqualTo("Mark Twain");
    Truth.assertThat(output.coordinates().latitude()).isEqualTo(3.0);

    // Test retrieve.
    outputs.forEach(
        input -> {
          if (input.owners().contains(testUser)) {
            assertDoesNotThrow(
                () -> harness.retrieve(TestComplex.class, input.id(), collection)
            );
          } else {
            assertThrows(
                ItemNotFoundException.class,
                () -> harness.retrieve(TestComplex.class, input.id(), collection)
            );
          }
        }
    );

    // Test update.
    outputs.forEach(
        (final TestComplex input) -> {
          if (input.owners().contains(testUser)) {
            assertDoesNotThrow(
                () -> harness.update(TestComplex.class, input.id(), collection, TestComplexInput.class, input)
            );
          } else {
            assertThrows(
                ItemNotFoundException.class,
                () -> harness.update(TestComplex.class, input.id(), collection, TestComplexInput.class, input)
            );
          }
        }
    );

    // Test delete.
    outputs.forEach(
        (final TestComplex input) -> {
          if (input.owners().contains(testUser)) {
            assertDoesNotThrow(
                () -> harness.delete(TestComplex.class, input.id(), collection)
            );
          } else {
            assertThrows(
                ItemNotFoundException.class,
                () -> harness.delete(TestComplex.class, input.id(), collection)
            );
          }
        }
    );

  }

  @Test
  void testQuery() {
    final var collection = TableKey.parse("tenant:testQuery");
    final var harness = new DynamoDbConnector(
        config,
        monitoringManager,
        testComponent.simpleRuleEngineProvider().provide(
            Set.of(
                new GuestCustomersCanOnlyViewSelf()
            )
        ),
        RuleEngine.empty()
    );
    harness.configure(testComponent.jsonSerde());
    harness.init();

    // Create a collection of customers.
    final var inputs = List.of(
        _TestComplexInput.builder()
            .name("John Smith")
            .owners(List.of("john", "foo"))
            .coordinates(_Coordinates.builder().longitude(1.0).latitude(1.0).build())
            .build(),
        _TestComplexInput.builder()
            .name("Jane Doe")
            .owners(List.of("jane", "bar"))
            .coordinates(_Coordinates.builder().longitude(2.0).latitude(2.0).build())
            .build(),
        _TestComplexInput.builder()
            .name("Mark Twain")
            .owners(List.of("mark", "foo"))
            .coordinates(_Coordinates.builder().longitude(3.0).latitude(3.0).build())
            .build(),
        _TestComplexInput.builder()
            .name("Art Vandelay")
            .owners(List.of("art", "bar"))
            .coordinates(_Coordinates.builder().longitude(4.0).latitude(4.0).build())
            .build()
    );

    inputs.stream().map(
            input -> harness.create(TestComplex.class, collection, TestComplexInput.class, input, TableDbConnector::defaultIdentifier)
        )
        .toList();

    final var ownedByFoo = harness.query(
        TestComplex.class,
        collection,
        Expressions.contains(
            Expressions.attribute("owners"),
            "foo"
        ),
        null,
        null
    );
    Truth.assertThat(ownedByFoo.count()).isEqualTo(2);
    Truth.assertThat(ownedByFoo.data().map(TestComplexInput::name))
        .containsExactly("John Smith", "Mark Twain");

  }

  @Test
  void testFieldAccess() {
    final var collection = TableKey.parse("tenant:testFieldAccess");
    final var harness = new DynamoDbConnector(
        config,
        monitoringManager,
        RuleEngine.empty(),
        testComponent.simpleRuleEngineProvider().provide(
            Set.of(
                new GuestDenyOwners()
            )
        )
    );
    harness.configure(testComponent.jsonSerde());
    harness.init();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Create an item in the table with owners set.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var input = _TestComplexInput.builder()
        .name("John Smith")
        .owners(List.of("john", "foo"))
        .coordinates(_Coordinates.builder().latitude(1.2).longitude(3.4).build())
        .build();

    final var output = connector.create(TestComplex.class, collection, TestComplexInput.class, input, TableDbConnector::defaultIdentifier);

    assertSuccessMetrics("create");

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.id()).isNotNull();
    Truth.assertThat(output.id()).isNotNull();
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var expectedPartitionKey = collection.toString();
    final var expectedSortKey = EntityIdentifier.of(TestComplex.class, output).toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("name").isEqualTo("John Smith"),
        item -> item.getList("owners", EnhancedType.of(String.class)).isEqualTo(List.of("john", "foo"))
    );

    final var testUser = "mark";
    AuthContext.get().user(testUser);
    AuthContext.get().group("guest");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // List the items in the table and verify that owners are empty.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var listResult = harness.list(TestComplex.class, collection, null, null);

    Truth.assertThat(listResult.count()).isEqualTo(1);

    final var listItem = listResult.data().toList().get(0);
    Truth.assertThat(listItem.name()).isEqualTo("John Smith");
    Truth.assertThat(listItem.owners()).isNull();
    Truth.assertThat(listItem.coordinates().latitude()).isEqualTo(1.2);
    Truth.assertThat(listItem.coordinates().longitude()).isEqualTo(3.4);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Retrieve an item from the table and verify that owners are empty.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var retrieveResult = harness.retrieve(TestComplex.class, output.id(), collection);
    Truth.assertThat(retrieveResult.name()).isEqualTo("John Smith");
    Truth.assertThat(retrieveResult.owners()).isNull();
    Truth.assertThat(listItem.coordinates().latitude()).isEqualTo(1.2);
    Truth.assertThat(listItem.coordinates().longitude()).isEqualTo(3.4);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Attempt to edit an existing item in the table with existing owners and verify that the owners is unmodified.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var updateCause = assertThrows(
        AccessForbiddenException.class,
        () -> harness.update(
            TestComplex.class, output.id(), collection, TestComplexInput.class,
            _TestComplexInput.builder()
                .name("George Costanza")
                .owners(List.of("johnson", "johnson"))
                .coordinates(_Coordinates.builder().latitude(5.6).longitude(7.8).build())
                .build()
        )
    );

    Truth.assertThat(updateCause).hasMessageThat().isEqualTo("user does not have permissions to modify the fields at the path [owners]");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Attempt to create an item with owners and verify that the owners is not set in the table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var createCause = assertThrows(
        AccessForbiddenException.class,
        () -> harness.create(
            TestComplex.class, collection, TestComplexInput.class,
            _TestComplexInput.builder()
                .name("Art Vandelay")
                .owners(List.of("bar", "baz"))
                .coordinates(_Coordinates.builder().latitude(5.6).longitude(7.8).build())
                .build(),
            TableDbConnector::defaultIdentifier
        )
    );

    Truth.assertThat(createCause).hasMessageThat().isEqualTo("user does not have permissions to modify the fields at the path [owners]");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Now create an item without the restricted fields.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var createResponse = harness.create(
        TestComplex.class, collection, TestComplexInput.class,
        _TestComplexInput.builder()
            .name("Art Vandelay")
            .coordinates(_Coordinates.builder().latitude(5.6).longitude(7.8).build())
            .build(),
        TableDbConnector::defaultIdentifier
    );

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table)
            .item(expectedPartitionKey, EntityIdentifier.of(TestComplex.class, createResponse).toString()),
        Subject::isNotNull,
        item -> item.getString("name").isEqualTo("Art Vandelay"),
        item -> item.getList("owners", EnhancedType.of(String.class)).isNull()
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Finally update an item without the restricted fields.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    harness.update(
        TestComplex.class, output.id(), collection, TestComplexInput.class,
        _TestComplexInput.builder()
            .name("Jerry Seinfeld")
            .coordinates(_Coordinates.builder().latitude(5.6).longitude(7.8).build())
            .build()
    );

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table)
            .item(expectedPartitionKey, EntityIdentifier.of(TestComplex.class, output).toString()),
        Subject::isNotNull,
        item -> item.getString("name").isEqualTo("Jerry Seinfeld"),
        item -> item.getList("owners", EnhancedType.of(String.class)).isEqualTo(List.of("john", "foo"))
    );

  }

  @Test
  void testCheck() throws Exception {
    final var status = connector.check();
    Truth.assertThat(status.healthy()).isTrue();
    Truth.assertThat(status.implementation()).isEqualTo(connector.getClass());
    Truth.assertThat(status.name()).isEqualTo("myTestDataSource");
    Truth.assertThat(status.message()).isNull();
    Truth.assertThat(status.error()).isNull();
  }

  private void assertSuccessMetrics(@Nonnull final String operation) {
    assertMetrics(operation, 1, 0);
  }

  private void assertFailureMetrics(@Nonnull final String operation) {
    assertMetrics(operation, 1, 1);
  }

  private void assertMetrics(@Nonnull final String operation, final long requestCount, final double failureCount) {
    assertAll(
        Truth.assertAbout(monitoringManagers())
            .that(monitoringManager)
            .hasTimerWithNameAndTagsThat(
                "dynamodb.requests",
                "db", "myTestDataSource",
                "operation", operation
            ),
        (TimerSubject timer) -> timer.hasCountThat().isEqualTo(requestCount),
        (TimerSubject timer) -> timer.hasTotalTimeThat(TimeUnit.NANOSECONDS).isGreaterThan(0),
        (TimerSubject timer) -> timer.hasMaxThat(TimeUnit.NANOSECONDS).isGreaterThan(0),
        (TimerSubject timer) -> timer.hasMeanThat(TimeUnit.NANOSECONDS).isGreaterThan(0)
    );

    Truth.assertAbout(monitoringManagers())
        .that(monitoringManager)
        .hasCounterWithNameAndTagsThat(
            "dynamodb.request.failures",
            "db", "myTestDataSource",
            "operation", operation
        )
        .hasCountThat()
        .isEqualTo(failureCount);
  }

  private static Stream<Arguments> testFailureModeSdkExceptionArguments() {
    final var collection = TableKey.parse("Tenant:testFailureModeSdkExceptionArguments");
    final TestPhoneNumberInput input = _TestPhoneNumberInput.builder().phone("555-555-5555").build();
    return Stream.<Arguments>builder()
        .add(
            Arguments.of(
                "create",
                (Consumer<DynamoDbConnector>) connector -> connector.create(
                    TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input, TableDbConnector::defaultIdentifier
                ),
                SimpleMessage.of(
                    "could not create TestPhoneNumber in the collection Tenant:testFailureModeSdkExceptionArguments"
                )
            )
        )
        .add(
            Arguments.of(
                "retrieve",
                (Consumer<DynamoDbConnector>) connector -> connector.retrieve(
                    TestPhoneNumber.class, "123", collection
                ),
                SimpleMessage.of(
                    "could not retrieve TestPhoneNumber with id 123 in the collection Tenant:testFailureModeSdkExceptionArguments"
                )
            )
        )
        .add(
            Arguments.of(
                "update",
                (Consumer<DynamoDbConnector>) connector -> connector.update(
                    TestPhoneNumber.class, "123", collection, TestPhoneNumberInput.class, input
                ),
                SimpleMessage.of(
                    "could not update TestPhoneNumber with id 123 in the collection Tenant:testFailureModeSdkExceptionArguments"
                )
            )
        )
        .add(
            Arguments.of(
                "delete",
                (Consumer<DynamoDbConnector>) connector -> connector.delete(
                    TestPhoneNumber.class, "123", collection
                ),
                SimpleMessage.of(
                    "could not delete TestPhoneNumber with id 123 in the collection Tenant:testFailureModeSdkExceptionArguments"
                )
            )
        )
        .add(
            Arguments.of(
                "upsert",
                (Consumer<DynamoDbConnector>) connector -> connector.upsert(
                    TestPhoneNumber.class, "123", collection, TestPhoneNumberInput.class, input
                ),
                SimpleMessage.of(
                    "could not upsert TestPhoneNumber with id 123 in the collection Tenant:testFailureModeSdkExceptionArguments"
                )
            )
        )
        .add(
            Arguments.of(
                "list",
                (Consumer<DynamoDbConnector>) connector -> connector.list(
                    TestPhoneNumber.class, collection, null, null
                ),
                SimpleMessage.of(
                    "could not list TestPhoneNumbers in the collection Tenant:testFailureModeSdkExceptionArguments"
                )
            )
        )
        .build();
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          JsonModule.class,
          DatesModule.class,
          SimpleRuleModule.class
      }
  )
  interface TestComponent {

    @Json
    Serde jsonSerde();

    SimpleRuleEngineProvider simpleRuleEngineProvider();

  }

}
