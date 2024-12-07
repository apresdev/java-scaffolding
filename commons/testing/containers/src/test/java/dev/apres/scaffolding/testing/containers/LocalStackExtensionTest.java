package dev.apres.scaffolding.testing.containers;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;

class LocalStackExtensionTest extends BaseTest {

  private static final String SqsQueueUnderTest = "DdbTableUnderTest";
  private static final String DdbTableUnderTest = "DdbTableUnderTest";

  @RegisterExtension
  static final LocalStackExtension localstack = LocalStackExtension.builder()
      .withDynamoDbTable(tableUnderTest())
      .withSqsQueue(SqsQueueUnderTest)
      .build();

  /**
   * Verifies that the DynamoDb table was created matching the given create request.
   */
  @Test
  void testDynamoDbTable() {

    try (var dynamoDb = localstack.dynamoDb()) {

      final var output = dynamoDb.describeTable(
          DescribeTableRequest.builder()
              .tableName(DdbTableUnderTest)
              .build()
      );

      Truth.assertThat(output.table().attributeDefinitions())
          .containsExactly(
              AttributeDefinition.builder()
                  .attributeName("pk")
                  .attributeType(ScalarAttributeType.S)
                  .build(),
              AttributeDefinition.builder()
                  .attributeName("sk")
                  .attributeType(ScalarAttributeType.S)
                  .build()
          );

      Truth.assertThat(output.table().keySchema())
          .containsExactly(
              KeySchemaElement.builder()
                  .attributeName("pk")
                  .keyType(KeyType.HASH)
                  .build(),
              KeySchemaElement.builder()
                  .attributeName("sk")
                  .keyType(KeyType.RANGE)
                  .build()
          );

      Truth.assertThat(output.table().provisionedThroughput().readCapacityUnits()).isEqualTo(10L);
      Truth.assertThat(output.table().provisionedThroughput().writeCapacityUnits()).isEqualTo(10L);

    }

  }

  /**
   * Verifies that the SQS queue was created.
   */
  @Test
  void testSqs() {

    try (var sqs = localstack.sqs()) {

      // Lookup the SQS queue.
      final var output = sqs.getQueueUrl(
          GetQueueUrlRequest.builder()
              .queueName(SqsQueueUnderTest)
              .build()
      );

      Truth.assertThat(output.queueUrl()).matches(
          Messages.format(
              "{}://sqs.{}.localhost:\\d+/\\d+/{}",
              localstack.endpoint().getScheme(),
              localstack.region(),
              SqsQueueUnderTest
          )
      );
    }

  }

  @Nonnull
  static CreateTableRequest tableUnderTest() {
    return CreateTableRequest.builder()
        .tableName(DdbTableUnderTest)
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
        .provisionedThroughput(
            ProvisionedThroughput.builder()
                .readCapacityUnits(10L)
                .writeCapacityUnits(10L)
                .build()
        )
        .build();
  }

}
