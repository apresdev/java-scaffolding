package dev.apres.scaffolding.queue.sqs;

public final class SqsLimits {

  /**
   * The maximum number of messages that can be fetched in a single ReceiveMessage call.
   */
  public static final int MAX_BATCH_SIZE = 10;
  /**
   * The maximum wait time in a long poll.
   */
  public static final int MAX_LONG_POLL_SECONDS = 20;

  /**
   * Hide the constructor of this utility class.
   */
  private SqsLimits() {
    throw new AssertionError();
  }

}
