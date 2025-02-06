package dev.apres.scaffolding.queue.sqs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.BlockingDeque;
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
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageBatchRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageBatchResponse;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.config.common.ToggleConfig.State;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.queue.QueueConsumer;
import dev.apres.scaffolding.queue.QueueConsumerException;
import dev.apres.scaffolding.queue.QueueMessage;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.testing.containers.LocalStackExtension;

class SqsConnectorIntegrationTest extends BaseTest {

  @RegisterExtension
  static final LocalStackExtension localstack = LocalStackExtension.builder()
      .withSqs()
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
        () -> new SqsConnector(monitoringManager)
            .configure(_SqsConfig.builder()
                           .name("testInitNoLocalStack")
                           .region("us-east-1")
                           .queue("testInitNoLocalStack")
                           .build())
            .init()
    );
  }

  /**
   * Tests building the Sqs connection without the custom endpoint and custom keys.
   */
  @Test
  void testPublish() throws Exception {
    final var queueName = "testPublish";
    testPublish(connector(queueName), queueName);
  }

  /**
   * Tests re-configuring the connector with existing subscribers.
   */
  @Test
  void testReconfigure() throws Exception {
    final var queueName1 = "testReconfigure1";
    SqsConnector connector = connector(queueName1);
    // CHECKSTYLE.OFF: VariableDeclarationUsageDistance
    BlockingDeque<QueueMessage> channel = testPublish(connector, queueName1);
    // CHECKSTYLE.ON: VariableDeclarationUsageDistance
    final var queueName2 = "testReconfigure2";
    String queueUrl = createQueue(queueName2);
    connector.onEvent(new ConfigChangedEvent(_SqsConfig.builder()
                                                 .endpoint(localstack.endpoint().toString())
                                                 .accessKey(localstack.accessKey())
                                                 .secretKey(localstack.secretKey())
                                                 .region(localstack.region())
                                                 .name(queueName1)
                                                 .queue(queueName2)
                                                 .build(), List.of("queue")));

    // Publish a message on the original queue name, should not be consumed.
    sqs.sendMessage(
        SendMessageRequest.builder()
            .queueUrl(sqs.getQueueUrl(
                    GetQueueUrlRequest.builder()
                        .queueName(queueName1)
                        .build()
                )
                          .queueUrl())
            .messageBody("This is a message on the old queue name")
            .build()
    );

    // Publish a message on the new queue name, should be consumed.
    final var newMessage = sqs.sendMessage(
        SendMessageRequest.builder()
            .queueUrl(queueUrl)
            .messageBody("This is a message on the new queue name")
            .build()
    );

    // make sure we've consumed the messages
    Thread.sleep(100);

    final var msg = channel.poll(5, TimeUnit.SECONDS);
    Truth.assertThat(msg).isNotNull();
    Truth.assertThat(msg.id()).isEqualTo(newMessage.messageId());
    Truth.assertThat(msg.payload()).isEqualTo("This is a message on the new queue name");

  }

  /**
   * Tests that when the config is not enabled, we're not consuming from the queue.
   */
  @Test
  void testDisabled() throws Exception {
    final var queueName = "testDisabled";
    final var harness = connector(queueName, false);
    final var queueUrl = createQueue(queueName);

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
      sqs.sendMessage(
          SendMessageRequest.builder()
              .queueUrl(queueUrl)
              .messageBody("This is the first message")
              .build()
      );

      // This is suboptimal.  I'm trying to force the consumer loop to invoke a second blocking call to receiveMessages to ensure that closing the
      // consumer un-blocks this thread...
      Thread.sleep(100);

      // Verify we didn't consume anything
      final var msg1 = channel.poll(5, TimeUnit.SECONDS);
      Truth.assertThat(msg1).isNull();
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
    Truth.assertThat(cause).hasMessageThat().isEqualTo("failed to retrieve queue URL for 'testConsumeMissingQueue'");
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
    final var connector = new SqsConnector(mock(MonitoringManager.class)).configure(mock(SqsConfig.class));

    connector.register(terminator);
    verify(terminator, times(1)).register(connector, Priority.HIGH);
  }

  SqsConnector connector(@Nonnull final String queue) {
    return connector(queue, true);
  }

  SqsConnector connector(@Nonnull final String queue, final boolean enabled) {
    // Configure Sqs to connect to localstack.
    final var config = _SqsConfig.builder()
        .endpoint(localstack.endpoint().toString())
        .accessKey(localstack.accessKey())
        .secretKey(localstack.secretKey())
        .region(localstack.region())
        .name(queue)
        .queue(queue)
        .state(enabled ? State.ON : State.OFF)
        .build();

    // Create the connector.
    final var sqsConnector = new SqsConnector(monitoringManager).configure(config);
    sqsConnector.register(terminator);

    // Test termination prior to initialization.
    sqsConnector.terminate();

    // Initialize the connector.
    sqsConnector.init();

    return sqsConnector;
  }

  @Test
  void testCheck() throws Exception {
    createQueue("testCheck");
    final var status = connector("testCheck").check();
    Truth.assertThat(status.healthy()).isTrue();
    Truth.assertThat(status.implementation()).isEqualTo(SqsConnector.class);
    Truth.assertThat(status.name()).isEqualTo("testCheck");
    Truth.assertThat(status.message()).isNull();
    Truth.assertThat(status.error()).isNull();
  }

  @Test
  void testCheckNoQueue() throws Exception {
    final var status = connector("testNoQueue").check();
    Truth.assertThat(status.healthy()).isFalse();
    Truth.assertThat(status.implementation()).isEqualTo(SqsConnector.class);
    Truth.assertThat(status.name()).isEqualTo("testNoQueue");
    Truth.assertThat(status.message()).isNull();
    Truth.assertThat(status.error()).isNull();
  }

  @BeforeEach
  void setupTest() {

    meterRegistry = new SimpleMeterRegistry();
    doReturn(meterRegistry).when(monitoringManager).registry();

    sqs = localstack.sqs();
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

  private LinkedBlockingDeque<QueueMessage> testPublish(final SqsConnector harness, final String queueName) throws Exception {
    final var queueUrl = createQueue(queueName);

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
    return channel;
  }

}
