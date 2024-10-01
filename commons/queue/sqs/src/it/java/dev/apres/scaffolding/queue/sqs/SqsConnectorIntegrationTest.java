package dev.apres.scaffolding.queue.sqs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.Mock;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageBatchRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageBatchResponse;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import dev.apres.scaffolding.db.dynamodb.LocalStackExtension;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.queue.QueueConsumer;
import dev.apres.scaffolding.queue.QueueConsumerException;
import dev.apres.scaffolding.queue.QueueMessage;
import dev.apres.scaffolding.test.BaseTest;

class SqsConnectorIntegrationTest extends BaseTest {

  static final String QUEUE_UNDER_TEST = "myTestQueue";

  @RegisterExtension
  static final LocalStackExtension localstack = LocalStackExtension.builder()
      .build();

  SqsClient sqs;

  @Mock
  Terminator terminator;
  SimpleMeterRegistry meterRegistry;
  @Mock
  MonitoringManager monitoringManager;

  /**
   * Tests building the Sqs connection without the custom endpoint and custom keys.
   */
  @Test
  void testInitNoLocalStack() {

    assertDoesNotThrow(
        () -> new SqsConnector(
            _SqsConfig.builder()
                .name("testInitNoLocalStack")
                .region("us-east-1")
                .queue("testInitNoLocalStack")
                .build(),
            monitoringManager
        ).init()
    );
  }

  /**
   * Tests building the Sqs connection without the custom endpoint and custom keys.
   */
  @Test
  void testPublish() throws Exception {
    final var queueName = "testPublish";
    final var queueUrl = createQueue(queueName);
    final var harness = connector(queueName);

    // Create a queue consumer that delivers the message to a future.
    final var channel = new LinkedBlockingDeque<QueueMessage>();
    final var consumer = new QueueConsumer() {
      @Override
      public void consume(final QueueMessage message) {
        channel.offer(message);
      }
    };

    // Subscribe to the connector.
    try (var ignored = harness.subscribe(consumer)) {
      // Publish the message.
      final var result1 = sqs.sendMessage(
          SendMessageRequest.builder()
              .queueUrl(queueUrl)
              .messageBody("This is the first message")
              .build()
      );

      // Publish the message.
      final var result2 = sqs.sendMessage(
          SendMessageRequest.builder()
              .queueUrl(queueUrl)
              .messageBody("This is the second message")
              .build()
      );

      // This is suboptimal.  I'm trying to force the consumer loop to invoke a second blocking call to receiveMessages to ensure that closing the
      // consumer un-blocks this thread...
      Thread.sleep(100);

      // Verify the message contents
      final var msg1 = channel.poll(5, TimeUnit.SECONDS);
      Truth.assertThat(msg1).isNotNull();
      Truth.assertThat(msg1.id()).isEqualTo(result1.messageId());
      Truth.assertThat(msg1.payload()).isEqualTo("This is the first message");

      // Verify the message contents
      final var msg2 = channel.poll(5, TimeUnit.SECONDS);
      Truth.assertThat(msg2).isNotNull();
      Truth.assertThat(msg2.id()).isEqualTo(result2.messageId());
      Truth.assertThat(msg2.payload()).isEqualTo("This is the second message");
    }
  }

  /**
   * Tests building the Sqs connection without the custom endpoint and custom keys.
   */
  @Test
  void testConsumeMissingQueue() throws Exception {
    final var queueName = "testConsumeMissingQueue";
    // Delete the queue
    final var harness = connector(queueName);

    // Create a queue consumer that delivers the message to a future.
    final var consumer = mock(QueueConsumer.class);

    final var cause = assertThrows(QueueConsumerException.class, () -> harness.subscribe(consumer));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("failed to retrieve queue URL");
  }

  /**
   * Tests building the Sqs connection without the custom endpoint and custom keys.
   */
  @Test
  void testReceiveMessageFails() throws Exception {
    final var queueName = "testReceiveMessageFails";
    // Delete the queue
    createQueue(queueName);
    final var harness = connector(queueName);

    // Mock an exception on receiveMessage.
    harness.sqs = spy(harness.sqs);
    final var future = mock(CompletableFuture.class);

    doThrow(new ExecutionException(new RuntimeException("fail")))
        .when(future)
        .get();

    doReturn(future)
        .when(harness.sqs)
        .receiveMessage(any(ReceiveMessageRequest.class));

    // Create a queue consumer that delivers the message to a future.
    final var consumer = mock(QueueConsumer.class);

    try (var ignored = harness.subscribe(consumer)) {
      // This is an antipattern.
      Thread.sleep(100);
    }

    verify(consumer, times(0)).consume(any());
  }

  /**
   * Tests building the Sqs connection without the custom endpoint and custom keys.
   */
  @Test
  void testConsumeFails() throws Exception {
    final var queueName = "testConsumeFails";
    // Delete the queue
    final var url = createQueue(queueName);
    final var harness = connector(queueName);

    // Delete the queue
    sqs.sendMessage(SendMessageRequest.builder().queueUrl(url).messageBody("test").build());

    // Create a queue consumer that delivers the message to a future.
    final var consumer = mock(QueueConsumer.class);
    doThrow(new RuntimeException("fail")).when(consumer).consume(any());

    // Subscribe to the connector.
    try (var ignored = harness.subscribe(consumer)) {
      // This is an antipattern.
      Thread.sleep(100);
    }
    verify(consumer, times(1)).consume(any());
  }

  /**
   * Tests building the Sqs connection without the custom endpoint and custom keys.
   */
  @SuppressWarnings("unchecked")
  @Test
  void testDeleteMessageFails() throws Exception {
    final var queueName = "testDeleteMessageFails";
    final var url = createQueue(queueName);
    final var harness = connector(queueName);

    harness.sqs = spy(harness.sqs);
    final var future = mock(CompletableFuture.class);

    final var onCallback = new CompletableFuture<String>();

    // Mock the deleteMessageBatch to return our future.
    doReturn(future).when(harness.sqs).deleteMessageBatch(any(DeleteMessageBatchRequest.class));

    // Make our future invoke the callback with an error.
    doAnswer((mock) -> {
      final var err = new Exception("failed");
      final var callback = (BiConsumer<DeleteMessageBatchResponse, Throwable>) mock.getArguments()[0];
      callback.accept(null, err);
      onCallback.complete("done");
      return future;
    })
        .when(future)
        .whenComplete(any());

    // Publish the message.
    sqs.sendMessage(
        SendMessageRequest.builder()
            .queueUrl(url)
            .messageBody("This is the first message")
            .build()
    );

    try (var ignored = harness.subscribe(mock(QueueConsumer.class))) {
      onCallback.get();
      // TODO: This is an antipattern.  Counter-intuitively, this is a hint to speed up the test
      Thread.sleep(100);
    }
    harness.terminate();
  }

  @Test
  void testRegister() {
    final var terminator = mock(Terminator.class);
    final var connector = new SqsConnector(mock(SqsConfig.class), mock(MonitoringManager.class));

    connector.register(terminator);
    verify(terminator, times(1)).register(connector, Priority.HIGH);
  }

  SqsConnector connector(@Nonnull final String queue) {
    // Configure Sqs to connect to localstack.
    final var config = _SqsConfig.builder()
        .endpoint(localstack.endpoint().toString())
        .accessKey(localstack.accessKey())
        .secretKey(localstack.secretKey())
        .region(localstack.region())
        .name(queue)
        .queue(queue)
        .build();

    // Create the connector.
    final var sqsConnector = new SqsConnector(config, monitoringManager);
    sqsConnector.register(terminator);

    // Test termination prior to initialization.
    sqsConnector.terminate();

    // Initialize the connector.
    sqsConnector.init();

    return sqsConnector;
  }

  @BeforeEach
  void setupTest() {

    meterRegistry = new SimpleMeterRegistry();
    doReturn(meterRegistry).when(monitoringManager).registry();

    sqs = SqsClient.builder()
        .endpointOverride(localstack.endpoint())
        .region(Region.of(localstack.region()))
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    localstack.accessKey(),
                    localstack.secretKey()
                )
            )
        )
        .build();
  }

  String createQueue(@Nonnull final String queue) {
    sqs.createQueue(
        CreateQueueRequest.builder()
            .queueName(queue)
            .build()
    );

    return sqs.getQueueUrl(
            GetQueueUrlRequest.builder()
                .queueName(queue)
                .build()
        )
        .queueUrl();

  }

}
