package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.test.TestHelper.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.inject.Singleton;

import com.google.common.truth.Subject;
import com.google.common.truth.Truth;
import dagger.Component;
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
import software.amazon.awssdk.enhanced.dynamodb.TableMetadata;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.ItemAlreadyExistsException;
import dev.apres.scaffolding.db.ItemNotFoundException;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.TableListResponse;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.test.BaseTest;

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
  JsonComponent jsonComponent;

  protected JsonComponent jsonComponent() {
    return DaggerDynamoDbConnectorIntegrationTest_JsonComponent.create();
  }

  @BeforeEach
  void setupTest() {

    jsonComponent = jsonComponent();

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
    connector = new DynamoDbConnector(config);
    connector.configure(jsonComponent.jsonSerde());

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
      final DynamoDbConnector dynamoDbConnector = new DynamoDbConnector(
          _DynamoDbConfig.builder()
              .name("testBuildWithoutLocalStack")
              .table("testBuildWithoutLocalStackTable")
              .region("us-east-1")
              .build()
      );

      dynamoDbConnector.init();
    });
  }

  @Test
  void testCreateWithAutoGeneratedIdentifier() {
    final TableKey collection = TableKey.parse("tenant:testCreateWithAutoGeneratedIdentifier");
    final TestPhoneNumberInput input = _TestPhoneNumberInput.builder().phone("555-555-5555").build();

    final TestPhoneNumber output = connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input);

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
    final String expectedPartitionKey = collection.toString();
    final String expectedSortKey = EntityIdentifier.fromClass(TestPhoneNumber.class, output.id()).toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isNotNull(),
        item -> item.getString("id").isEqualTo(output.id()),
        item -> item.getString("phone").isEqualTo("555-555-5555"),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull()
    );
  }

  @Test
  void testCreateWithNaturalIdentifier() {
    final TableKey collection = TableKey.parse("tenant:testCreateWithNaturalIdentifier");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testCreateWithNaturalIdentifier")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    final TestCustomer output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input);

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
    final String expectedPartitionKey = collection.toString();
    final String expectedSortKey = EntityIdentifier.fromClass(TestCustomer.class, "testCreateWithNaturalIdentifier").toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testCreateWithNaturalIdentifier"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull()
    );

  }

  @Test
  void testCreateWithNaturalNumberIdentifier() {
    final TableKey collection = TableKey.parse("tenant:testCreateWithNaturalIdentifier");
    final TestNumberIdentifierInput input = _TestNumberIdentifierInput.builder()
        .id(16_548)
        .build();

    final TestNumberIdentifier output = connector.create(TestNumberIdentifier.class, collection, TestNumberIdentifierInput.class, input);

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
    final String expectedPartitionKey = collection.toString();
    final String expectedSortKey = EntityIdentifier.fromClass(TestNumberIdentifier.class, output.id().toString()).toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getInteger("id").isEqualTo(16_548),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull()
    );
  }

  @Test
  void testCreateWithNaturalBooleanIdentifier() {
    final TableKey collection = TableKey.parse("tenant:testCreateWithNaturalIdentifier");
    final TestBooleanIdentifierInput input = _TestBooleanIdentifierInput.builder()
        .id(true)
        .build();

    final TestBooleanIdentifier output = connector.create(TestBooleanIdentifier.class, collection, TestBooleanIdentifierInput.class, input);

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
    final String expectedPartitionKey = collection.toString();
    final String expectedSortKey = EntityIdentifier.fromClass(TestBooleanIdentifier.class, output.id().toString()).toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getBoolean("id").isEqualTo(true),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull()
    );

  }

  @Test
  void testRetrieve() {
    final TableKey collection = TableKey.parse("tenant:testRetrieve");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testRetrieve")
        .email("user@retrieve.com")
        .name("retrieve")
        .regDate(ZonedDateTime.now())
        .build();

    TestCustomer created = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input);

    Truth.assertThat(created).isNotNull();
    Truth.assertThat(created.email()).isNotNull();
    Truth.assertThat(created.createdAt()).isNotNull();
    Truth.assertThat(created.updatedAt()).isNotNull();
    Truth.assertThat(created.updatedAt()).isEqualTo(created.createdAt());
    Truth.assertThat(created.deletedAt()).isNull();

    final TestCustomer retrieved = connector.retrieve(TestCustomer.class, created.id(), collection);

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
    final TableKey collection = TableKey.parse("tenant:testUpdate");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testUpdate")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // First create the record.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    TestCustomer output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.email()).isNotNull();
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final String expectedPartitionKey = collection.toString();
    final String expectedSortKey = EntityIdentifier.fromClass(TestCustomer.class, "testUpdate").toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testUpdate"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull()
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Next, update the record.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final _TestCustomerInput input2 = _TestCustomerInput.builder().from(input)
        .email("user2@domain.com")
        .build();

    final TestCustomer output2 = connector.update(TestCustomer.class, output.id(), collection, TestCustomerInput.class, input2);

    Truth.assertThat(output2).isNotNull();
    Truth.assertThat(output2.email()).isNotNull();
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
        item -> item.getString("email").isEqualTo("user2@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isEqualTo(output2.createdAt().toString()),
        item -> item.getString("updatedAt").isEqualTo(output2.updatedAt().toString()),
        item -> item.getString("deletedAt").isNull()
    );

  }

  @Test
  void testDelete() {
    final TableKey collection = TableKey.parse("tenant:testDelete");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testDelete")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    TestCustomer output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.email()).isNotNull();
    Truth.assertThat(output.createdAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isNotNull();
    Truth.assertThat(output.updatedAt()).isEqualTo(output.createdAt());
    Truth.assertThat(output.deletedAt()).isNull();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure there actually is a record in the DynamoDB table.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final String expectedPartitionKey = collection.toString();
    final String expectedSortKey = EntityIdentifier.fromClass(TestCustomer.class, "testDelete").toString();

    assertAll(
        DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey),
        Subject::isNotNull,
        item -> item.getString("id").isEqualTo("testDelete"),
        item -> item.getString("email").isEqualTo("user@domain.com"),
        item -> item.getString("name").isEqualTo("domain"),
        item -> item.getString("regDate").isNotNull(),
        item -> item.getString("createdAt").isNotNull(),
        item -> item.getString("updatedAt").isNotNull(),
        item -> item.getString("deletedAt").isNull()
    );

    connector.delete(TestCustomer.class, output.id(), collection);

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
        item -> item.getString("deletedAt").isNotNull()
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
  void testList() {
    final TableKey collection = TableKey.parse("tenant:testList");

    IntStream.rangeClosed(1, 5).forEach((i) -> {
      final TestCustomerInput input = _TestCustomerInput.builder()
          .id("customer" + i)
          .name("customer" + i)
          .email("customer." + i + ".list.com")
          .regDate(ZonedDateTime.now())
          .build();

      connector.create(TestCustomer.class, collection, TestCustomerInput.class, input);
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

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input);
    });

    final TableListResponse<TestPhoneNumber> listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);
    final List<TestPhoneNumber> phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(9);

    final TableListResponse<TestCustomer> listCustomerResult = connector.list(TestCustomer.class, collection, null, null);
    Truth.assertThat(listCustomerResult.count()).isEqualTo(5);
    final List<TestCustomer> customerItems = listCustomerResult.data().toList();
    Truth.assertThat(customerItems).hasSize(5);
  }

  @Test
  void testListWithLimit() {
    final TableKey collection = TableKey.parse("tenant:testListWithLimit");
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

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input);
    });

    final TableListResponse<TestPhoneNumber> listPhoneResult = connector.list(TestPhoneNumber.class, collection, limit, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);
    final List<TestPhoneNumber> phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(3);
  }

  @Test
  void testListWithOffset() {
    final TableKey collection = TableKey.parse("tenant:testListWithOffset");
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

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input);
    });

    final TableListResponse<TestPhoneNumber> listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, offset);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);
    final List<TestPhoneNumber> phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(4);
  }

  @Test
  void testListWithSoftDelete() {
    final TableKey collection = TableKey.parse("tenant:testListWithSoftDelete");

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

      connector.create(TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input);
    });

    List<TestPhoneNumber> phoneItems;
    TableListResponse<TestPhoneNumber> listPhoneResult;

    listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(9);

    phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(9);

    // Delete the first item and last item
    connector.delete(TestPhoneNumber.class, phoneItems.get(0).id(), collection);
    connector.delete(TestPhoneNumber.class, phoneItems.get(8).id(), collection);

    // There should now be two fewer items.
    listPhoneResult = connector.list(TestPhoneNumber.class, collection, null, null);
    Truth.assertThat(listPhoneResult.count()).isEqualTo(7);

    phoneItems = listPhoneResult.data().toList();
    Truth.assertThat(phoneItems).hasSize(7);
  }

  @Test
  void testUpsert() {
    final TableKey collection = TableKey.parse("tenant:testUpsert");
    final TestPhoneNumberInput input = _TestPhoneNumberInput.builder()
        .phone("123-456-7890")
        .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure the item does not exist.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final String expectedPartitionKey = collection.toString();
    final String expectedSortKey = EntityIdentifier.fromClass(TestPhoneNumber.class, "123").toString();

    DynamoDbTableSubject.assertThat(connector.table).item(expectedPartitionKey, expectedSortKey).isNull();
    assertThrows(ItemNotFoundException.class, () -> connector.retrieve(TestCustomer.class, "123", collection));

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Upsert to Create
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    TestPhoneNumber fromCreate = connector.upsert(TestPhoneNumber.class, "123", collection, TestPhoneNumberInput.class, input);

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
        item -> item.getString("deletedAt").isNull()
    );

    // Ensure the item does exist.
    final TestPhoneNumber createRetrieved = connector.retrieve(TestPhoneNumber.class, "123", collection);

    Truth.assertThat(createRetrieved.phone()).isEqualTo("123-456-7890");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Upsert to Update
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final TestPhoneNumberInput upsert2 = _TestPhoneNumberInput.builder().from(createRetrieved)
        .phone("555-555-5555")
        .build();

    TestPhoneNumber fromUpdate = connector.upsert(TestPhoneNumber.class, "123", collection, TestPhoneNumberInput.class, upsert2);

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
        item -> item.getString("deletedAt").isNull()
    );

    // Ensure the item does exist.
    final TestPhoneNumber updateRetrieved = connector.retrieve(TestPhoneNumber.class, "123", collection);

    Truth.assertThat(updateRetrieved.phone()).isEqualTo("555-555-5555");
  }

  // Failure Modes
  @Test
  void testFailureModeCreateExisting() {
    final TableKey collection = TableKey.parse("tenant:testFailureModeCreateExisting");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testFailureModeCreateExisting")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    final TestCustomer output = connector.create(TestCustomer.class, collection, TestCustomerInput.class, input);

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
        () -> connector.create(TestCustomer.class, collection, TestCustomerInput.class, input2)
    );

  }

  @Test
  void testFailureModeUpdateNonExisting() {
    final TableKey collection = TableKey.parse("tenant:testFailureModeUpdateNonExisting");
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

  }

  @Test
  void testFailureModeUpdateNonExistingInCurrentCollection() {
    final TableKey collection1 = TableKey.parse("tenant:testFailureModeUpdateNonExistingInCurrentCollection1");
    final TableKey collection2 = TableKey.parse("tenant:testFailureModeUpdateNonExistingInCurrentCollection2");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .email("user@domain.com")
        .id("testFailureModeUpdateNonExistingInCurrentCollection")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    // Create an item in the first collection.
    TestCustomerInput output = connector.create(TestCustomer.class, collection1, TestCustomerInput.class, input);

    // Attempt to update the item in the second collection, should fail.
    assertThrows(
        ItemNotFoundException.class,
        () -> connector.update(TestCustomer.class, output.id(), collection2, TestCustomerInput.class, output)
    );

  }

  @Test
  void testFailureModeDeleteNonExisting() {
    final TableKey collection1 = TableKey.parse("tenant:testFailureModeDeleteNonExisting1");
    final TableKey collection2 = TableKey.parse("tenant:testFailureModeDeleteNonExisting2");
    final TestCustomerInput input = _TestCustomerInput.builder()
        .id("testFailureModeDeleteNonExisting")
        .email("user@domain.com")
        .name("domain")
        .regDate(ZonedDateTime.now())
        .build();

    // Create an item in the first collection.
    TestCustomerInput output = connector.create(TestCustomer.class, collection1, TestCustomerInput.class, input);

    // Attempt to update the item in the second collection, should fail.
    assertThrows(
        ItemNotFoundException.class,
        () -> connector.update(TestCustomer.class, output.id(), collection2, TestCustomerInput.class, output)
    );

  }

  @Test
  void testFailureModeRetrieveUnknown() {
    final TableKey collection = TableKey.parse("tenant:testFailureModeRetrieveUnknown");

    assertThrows(
        ItemNotFoundException.class,
        () -> connector.retrieve(TestCustomer.class, "testFailureModeRetrieveUnknown", collection)
    );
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
      @Nonnull Consumer<DynamoDbConnector> test,
      @Nonnull Message expectedMessage

  ) throws Exception {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Point the dynamoDb clients at an unresolvable uri
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final DynamoDbClient throwingClient = DynamoDbClient.builder()
        .region(Region.of(localstack.region()))
        .endpointOverride(localstack.endpoint())
        .build();

    final DynamoDbEnhancedClient throwingEnhancedClient = DynamoDbEnhancedClient.builder()
        .dynamoDbClient(throwingClient)
        .build();

    final DynamoDbTable<EnhancedDocument> throwingTable = throwingEnhancedClient.table(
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
    final DbException cause = assertThrows(DbException.class, () -> test.accept(connector));

    Truth.assertThat(cause).hasMessageThat().isEqualTo(expectedMessage.message());
  }

  private static Stream<Arguments> testFailureModeSdkExceptionArguments() {
    final TableKey collection = TableKey.parse("Tenant:testFailureModeSdkExceptionArguments");
    final TestPhoneNumberInput input = _TestPhoneNumberInput.builder().phone("555-555-5555").build();
    return Stream.<Arguments>builder()
        .add(
            Arguments.of(
                "create",
                (Consumer<DynamoDbConnector>) connector -> connector.create(
                    TestPhoneNumber.class, collection, TestPhoneNumberInput.class, input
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
          DatesModule.class
      }
  )
  interface JsonComponent {

    @Json
    Serde jsonSerde();

  }

}
