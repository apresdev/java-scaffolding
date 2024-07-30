package dev.apres.scaffolding.monitoring;

import static com.google.common.truth.Truth.assertAbout;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.DoubleSubject;
import com.google.common.truth.FailureMetadata;
import com.google.common.truth.Subject;
import com.google.common.truth.Truth;
import io.micrometer.core.instrument.Counter;

import dev.apres.scaffolding.message.Messages;

/**
 * The CounterSubject is used to write assertions about expected values for counters.
 */
public class CounterSubject extends Subject {

  /**
   * The actual counter to test.
   */
  private final Counter counter;

  /**
   * Creates an instance of a CounterSubject.
   *
   * @param metadata the failure meta-data.
   * @param actual the acutal counter to test.
   */
  protected CounterSubject(@Nonnull final FailureMetadata metadata, @Nullable final Counter actual) {
    super(metadata, actual);
    this.counter = actual;
  }

  /**
   * Begins an assertion for the count value of the counter.
   *
   * @return a subject used to write assertions about a count value of the counter.
   */
  public DoubleSubject hasCountThat() {
    assertIsNotNull();

    return Truth.assertWithMessage(
            Messages.format("{}.count", this.counter.getId())
        )
        .that(this.counter.count());
  }

  /**
   * Asserts that the underlying metric is not null.
   */
  private void assertIsNotNull() {
    Truth.assertWithMessage("counter").that(this.counter).isNotNull();
  }

  /**
   * Begins an assert using a given {@link Counter}.
   *
   * @param subject The actual subject to inspect.
   * @return the subject used to write assertions about the items within the table.
   */
  public static CounterSubject assertThat(@Nullable final Counter subject) {
    return assertAbout(counters()).that(subject);
  }

  /**
   * Static method for getting the subject factory (for use with assertAbout()).
   *
   * @return the subject factory (for use with assertAbout())
   */
  public static Factory<CounterSubject, Counter> counters() {
    return CounterSubject::new;
  }

}
