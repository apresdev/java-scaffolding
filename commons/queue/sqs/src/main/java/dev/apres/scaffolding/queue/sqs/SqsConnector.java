package dev.apres.scaffolding.queue.sqs;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nonnull;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageBatchRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageBatchRequestEntry;
import software.amazon.awssdk.services.sqs.model.DeleteMessageBatchResponse;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.config.common.ToggleConfig.State;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.LogAware;
import dev.apres.scaffolding.log.Logs;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.pubsub.Subscriber;
import dev.apres.scaffolding.queue.QueueConnector;
import dev.apres.scaffolding.queue.QueueConsumer;
import dev.apres.scaffolding.queue.QueueConsumerException;
import dev.apres.scaffolding.queue.QueueConsumerSubscription;
import dev.apres.scaffolding.queue._QueueMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;
import dev.apres.scaffolding.util.Loop;

/**
 * A {@link QueueConnector} that works with the AWS Simple Queue Service (SQS).
 */
@SuppressWarnings({ "PMD.ExcessiveImports" })
    /* default */ class SqsConnector implements QueueConnector, Initializable, LogAware, Subscriber<ConfigChangedEvent> {

  /**
   * The logger for the class.
   */
  private static final Logger LOG = Logs.get(SqsConnector.class);
  /**
   * The Queue URL logging attribute key.
   */
  private static final String LOG_QUEUE = "queue";
  /**
   * The Queue URL logging attribute key.
   */
  private static final String LOG_QUEUE_URL = "queueUrl";
  /**
   * The receipt handles logging attribute key.
   */
  private static final String LOG_RECEIPT_HANDLES = "receiptHandles";
  /**
   * The AWS Region logging attribute key.
   */
  private static final String LOG_REGION = "region";
  /**
   * The Message Identifier logging attribute key.
   */
  private static final String LOG_MESSAGE_ID = "messageId";

  /**
   * The monitoring manager used to manage all connector metrics.
   */
  @Nonnull
  private final MonitoringManager monitoringManager;

  /**
   * Tracks the subscriptions managed by this connector.
   */
  private final List<QueueConsumerSubscription> subscriptions = Lists.newArrayList();
  /**
   * Tracks the consumers that subscribed to this connector.
   */
  private final List<QueueConsumer> consumers = Lists.newArrayList();
  /**
   * Lock to safely update the config when it is changed.
   */
  private final Object lock = new Object();

  /**
   * The SQS client.
   */
  @VisibleForTesting
  SqsAsyncClient sqs;

  /**
   * The SQS Queue configuration.
   */
  @Nonnull
  private SqsConfig config;
  /**
   * The Terminator registered with this connector (uses to ensure all subscriptions are terminated in the lifecycle hook).
   */
  private Terminator terminator;
  /**
   * The consumer timer.
   */
  private Timer consumeTimer;
  /**
   * The consume failure counter.
   */
  private Counter failCounter;
  /**
   * The consume failure counter.
   */
  private Counter deleteFailCounter;

  /**
   * Creates an instance of a SqsQueueConnector.
   */
  /* default */ SqsConnector(@Nonnull final MonitoringManager monitoringManager) {
    super();
    this.monitoringManager = monitoringManager;
  }

  @Override
  public QueueConsumerSubscription subscribe(@Nonnull final QueueConsumer consumer) {
    Check.notNull(consumer, "consumer");
    consumers.add(consumer);
    synchronized (lock) {
      return internalSubscribe(consumer);
    }
  }

  @Override
  public Logger log() {
    return LOG;
  }

  @Override
  public void terminate() {
    if (null != this.sqs) {
      this.sqs.close();
    }
  }

  @Override
  public void register(@Nonnull final Terminator terminator) {
    this.terminator = terminator;
    terminator.register(this, Priority.HIGH);
  }

  @Override
  public void init() {
    this.configureSqsClient();
    this.configureMetrics();
  }

  @Override
  @SuppressWarnings("PMD.CloseResource")
  public void onEvent(@Nonnull final ConfigChangedEvent event) {
    this.config = event.newConfig();
    // when the config changes
    synchronized (lock) {
      // shutdown all current subscriptions
      for (QueueConsumerSubscription subscription : subscriptions) {
        subscription.close();
      }
      subscriptions.clear();
      // close the SQS client
      terminate();
      // re-configure the SQS client and metrics to account for the config change
      this.configureSqsClient();
      this.configureMetrics();
      // re-subscribe the consumers
      for (QueueConsumer consumer : consumers) {
        internalSubscribe(consumer);
      }
    }
  }

  /* default */ SqsConnector configure(@Nonnull final SqsConfig config) {
    config.register(this);
    this.config = config;
    return this;
  }

  private void configureSqsClient() {
    // Extract the optional parameters.
    final var endpoint = Default.as(this.config.endpoint(), "");
    final var accessKey = Default.as(this.config.accessKey(), "");
    final var secretKey = Default.as(this.config.secretKey(), "");

    log().atInfo()
        .setMessage("initializing sqs connector")
        .addKeyValue(LOG_QUEUE, config.queue())
        .addKeyValue(LOG_REGION, config.region())
        .log();

    final var builder = SqsAsyncClient.builder()
        .region(Region.of(this.config.region()));

    // Initialize the endpoint.
    // This is mostly used for testing purposes.
    if (!endpoint.isEmpty()) {
      builder.endpointOverride(
          URI.create(endpoint)
      );
    }

    // Initialize the credential provider.
    // This is mostly used for testing purposes.
    if (!accessKey.isEmpty()) {
      builder.credentialsProvider(
          StaticCredentialsProvider.create(
              AwsBasicCredentials.create(
                  accessKey,
                  secretKey
              )
          )
      );
    }

    this.sqs = builder.build();
  }

  private void configureMetrics() {
    this.consumeTimer = this.monitoringManager.registry()
        .timer(
            "sqs.consume",
            LOG_QUEUE, this.config.queue()
        );

    this.failCounter = this.monitoringManager.registry()
        .counter(
            "sqs.failed",
            LOG_QUEUE, this.config.queue()
        );

    this.deleteFailCounter = this.monitoringManager.registry()
        .counter(
            "sqs.delete.failed",
            LOG_QUEUE, this.config.queue()
        );
  }

  private QueueConsumerSubscription internalSubscribe(@Nonnull final QueueConsumer consumer) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Fork the polling thread
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var running = new AtomicBoolean(true);
    final var asyncOp = new AtomicReference<Future<?>>(new CompletableFuture<DeleteMessageBatchResponse>());
    final var executor = Executors.newSingleThreadExecutor();
    final var queueUrl = queueUrl();
    executor.submit(() -> this.pollMessages(consumer, queueUrl, running, asyncOp));

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Return the closeable that can be used to shut down the consumer
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var subscription = new SqsQueueConsumerSubscription(running, asyncOp, executor);

    // Register the subscription with the connector's terminator.
    subscription.register(this.terminator);

    // add the subscription to the list so that they can be updated when the config changes
    subscriptions.add(subscription);

    // Return the subscription.
    return subscription;
  }

  private String queueUrl() {
    try {
      return this.sqs
          .getQueueUrl(
              GetQueueUrlRequest.builder()
                  .queueName(this.config.queue())
                  .build()
          )
          .get()
          .queueUrl();
    } catch (final InterruptedException | ExecutionException e) {
      throw new QueueConsumerException("failed to retrieve queue URL", e);
    }
  }

  /**
   * The main processing loop for the connector.
   * <p/>
   * Polls for messages, sends the messages to the consumer, then deletes the successful messages from the queue.
   *
   * @param consumer The queue consumer.
   */
  @SuppressWarnings({ "PMD.AvoidCatchingGenericException" })
  private void pollMessages(
      @Nonnull final QueueConsumer consumer,
      @Nonnull final String queueUrl,
      @Nonnull final AtomicBoolean running,
      @Nonnull final AtomicReference<Future<?>> asyncOp
  ) {

    final var batchSize = Default.as(this.config.batchSize(), SqsLimits.MAX_BATCH_SIZE);
    final var waitTimeSeconds = Default.as(this.config.waitTimeSeconds(), SqsLimits.MAX_LONG_POLL_SECONDS);

    while (running.get() && config.state() == State.ON) {

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Poll the queue for messages
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

      final ReceiveMessageResponse response;
      try {
        // Start a long poll.
        final var op = this.sqs.receiveMessage(
            ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(batchSize)
                .waitTimeSeconds(waitTimeSeconds)
                .build()
        );

        // Atomically set the cancellable future.  This is to allow the subscriber-close to shut down the request.
        asyncOp.set(op);

        // Get the response, this will block up to the wait time.
        response = op.get();

      } catch (final InterruptedException | CancellationException e) {

        // The consumer is being closed...
        continue;

      } catch (final ExecutionException e) {

        // Not sure what the default behaviour should be...
        log().atWarn()
            .setMessage("failed to receive messages")
            .addKeyValue(LOG_QUEUE_URL, queueUrl)
            .setCause(e)
            .log();

        continue;
      }

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Pass the messages to the consumer.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final var success = Lists.<Message>newArrayList();

      // Iterate through each message.
      for (final var message : response.messages()) {

        try {
          log().atTrace()
              .setMessage("consuming message")
              .addKeyValue(LOG_MESSAGE_ID, message.messageId())
              .log();

          // Invoke the consumer and time how long the consumer takes.
          this.consumeTimer.wrap(
                  () ->
                      consumer.consume(
                          _QueueMessage.builder()
                              .id(message.messageId())
                              .payload(message.body())
                              .build()
                      )
              )
              .run();

          log().atTrace()
              .setMessage("consumed message")
              .addKeyValue(LOG_MESSAGE_ID, message.messageId())
              .log();

          // Mark the message as success
          success.add(message);

        } catch (final RuntimeException e) {

          // Track the failure.
          log().atError()
              .setMessage("consumer failed to consume message")
              .addKeyValue(LOG_MESSAGE_ID, message.messageId())
              .setCause(e)
              .log();

          this.failCounter.increment();

        }
      }

      this.removeFromQueue(success, queueUrl);
    }

    log().atInfo()
        .setMessage("exiting poll loop")
        .addKeyValue(LOG_QUEUE_URL, queueUrl)
        .log();
  }

  /**
   * Deletes every successful message in a single DeleteMessageBatch request.
   *
   * @param messages The collection of successfully consumed messages.
   */
  private void removeFromQueue(
      @Nonnull final List<Message> messages,
      @Nonnull final String queueUrl
  ) {

    // Do nothing if the collection is empty.
    if (messages.isEmpty()) {
      return;
    }

    // Delete all messages in a single batch request.
    // Note, we don't set the async op on the delete call as this is expected to be a short-lived API.
    this.sqs
        .deleteMessageBatch(
            DeleteMessageBatchRequest.builder()
                .queueUrl(queueUrl)
                .entries(
                    Loop.map(
                        messages,
                        message -> DeleteMessageBatchRequestEntry.builder()
                            .id(message.messageId())
                            .receiptHandle(message.receiptHandle())
                            .build()
                    )
                )
                .build()
        )
        .whenComplete(
            (response, err) -> {

              if (null == response) {

                // Not sure what the default behaviour should be...
                log().atWarn()
                    .setMessage("failed to delete messages")
                    .addKeyValue(LOG_QUEUE_URL, queueUrl)
                    .addKeyValue(LOG_RECEIPT_HANDLES, (Object) Loop.map(messages, Message::receiptHandle))
                    .setCause(err)
                    .log();

                // Count the number of messages that could not be deleted.
                this.deleteFailCounter.increment(messages.size());

              }

            }
        );
  }

  private record SqsQueueConsumerSubscription(AtomicBoolean running, AtomicReference<Future<?>> asyncOp, ExecutorService executor)
      implements QueueConsumerSubscription {

    @Override
    public void close() {
      this.terminate();
    }

    @Override
    public void terminate() {
      // Set the running flag to false, this will cause the polling thread to gracefully exit the polling loop.
      running.set(false);

      // Cancel the current receiveMessage future.   This should wake up the polling thread if it is blocking...
      // This isn't guaranteed to wake up the thread, there is a race condition between the running check and the atomic Reference set...
      asyncOp.get().cancel(true);

      // Shutdown the executor.  This waits for the running thread to stop.
      executor.shutdown();
    }

    @Override
    public void register(@Nonnull final Terminator terminator) {
      terminator.registerBefore(this, SqsConnector.class);
    }

  }

}
