package dev.apres.scaffolding.monitoring;

import static com.google.common.truth.Truth.assertAbout;

import java.util.concurrent.TimeUnit;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.DoubleSubject;
import com.google.common.truth.FailureMetadata;
import com.google.common.truth.LongSubject;
import com.google.common.truth.Subject;
import com.google.common.truth.Truth;
import io.micrometer.core.instrument.Timer;

import dev.apres.scaffolding.message.Messages;

/**
 * The TimerSubject is used to write assertions about expected values for timers.
 */
public class TimerSubject extends Subject {

  /**
   * The actual timer to test.
   */
  @Nullable
  private final Timer timer;

  /**
   * Creates an instance of a TimerSubject.
   *
   * @param metadata the failure meta-data.
   * @param actual the actual timer to test.
   */
  protected TimerSubject(@Nonnull final FailureMetadata metadata, @Nullable final Timer actual) {
    super(metadata, actual);
    this.timer = actual;
  }

  /**
   * Begins an assertion for the count value of the timer.
   *
   * @return a subject used to write assertions about a count value of the timer.
   */
  public LongSubject hasCountThat() {
    assertIsNotNull();

    return Truth.assertWithMessage(
            Messages.format("{}.count", this.timer.getId())
        )
        .that(this.timer.count());
  }

  /**
   * Begins an assertion for the total time value of the timer.
   *
   * @param timeUnit the time unit to measure the total time in.
   * @return a subject used to write assertions about a total time value of the timer.
   */
  public DoubleSubject hasTotalTimeThat(@Nonnull final TimeUnit timeUnit) {
    assertIsNotNull();

    return Truth.assertWithMessage(
            Messages.format("{}.totalTime({})", this.timer.getId(), timeUnit)
        )
        .that(this.timer.totalTime(timeUnit));
  }

  /**
   * Begins an assertion for the mean time value of the timer.
   *
   * @param timeUnit the time unit to measure the total time in.
   * @return a subject used to write assertions about a mean time value of the timer.
   */
  public DoubleSubject hasMeanThat(@Nonnull final TimeUnit timeUnit) {
    assertIsNotNull();

    return Truth.assertWithMessage(
            Messages.format("{}.mean({})", this.timer.getId(), timeUnit)
        )
        .that(this.timer.mean(timeUnit));
  }

  /**
   * Begins an assertion for the max time value of the timer.
   *
   * @param timeUnit the time unit to measure the total time in.
   * @return a subject used to write assertions about a max time value of the timer.
   */
  public DoubleSubject hasMaxThat(@Nonnull final TimeUnit timeUnit) {
    assertIsNotNull();

    return Truth.assertWithMessage(
            Messages.format("{}.max({})", this.timer.getId(), timeUnit)
        )
        .that(this.timer.max(timeUnit));
  }

  /**
   * Asserts that the underlying metric is not null.
   */
  private void assertIsNotNull() {
    Truth.assertWithMessage("timer").that(this.timer).isNotNull();
  }

  /**
   * Begins an assert using a given {@link Timer}.
   *
   * @param subject The actual subject to inspect.
   * @return the subject used to write assertions about the items within the table.
   */
  public static TimerSubject assertThat(@Nullable final Timer subject) {
    return assertAbout(timers()).that(subject);
  }

  /**
   * Static method for getting the subject factory (for use with assertAbout()).
   *
   * @return the subject factory (for use with assertAbout())
   */
  public static Factory<TimerSubject, Timer> timers() {
    return TimerSubject::new;
  }

}
