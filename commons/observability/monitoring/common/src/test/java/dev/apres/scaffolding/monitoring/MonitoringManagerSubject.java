package dev.apres.scaffolding.monitoring;

import static com.google.common.truth.Truth.assertAbout;
import static dev.apres.scaffolding.monitoring.CounterSubject.counters;
import static dev.apres.scaffolding.monitoring.TimerSubject.timers;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.FailureMetadata;
import com.google.common.truth.Subject;
import com.google.common.truth.Truth;

/**
 * The MonitoringManagerSubject is the main entry point for writing assertions about metrics.  It can be used to write assertions about expected
 * values for: timers and counters.
 */
public class MonitoringManagerSubject extends Subject {

  /**
   * The actual monitoring manager.
   */
  @Nullable
  private final MonitoringManager monitoringManager;

  /**
   * Creates an instance of a MonitoringManagerSubject.
   *
   * @param metadata the failure meta-data.
   * @param actual the actual monitoring manager to test.
   */
  protected MonitoringManagerSubject(@Nonnull final FailureMetadata metadata, @Nullable final MonitoringManager actual) {
    super(metadata, actual);
    monitoringManager = actual;
  }

  /**
   * Begins an assertion for a given timer.
   *
   * @param name the metric name.
   * @param tags the metric tags.
   * @return a subject used to write assertions about a given timer.
   */
  public TimerSubject hasTimerWithNameAndTagsThat(final String name, final String... tags) {
    Truth.assertWithMessage("expected monitoringManager to not be null").that(this.monitoringManager).isNotNull();

    return assertAbout(timers()).that(
        monitoringManager.registry().timer(name, tags)
    );
  }

  /**
   * Begins an assertion for a given counter.
   *
   * @param name the metric name.
   * @param tags the metric tags.
   * @return a subject used to write assertions about a given counter.
   */
  public CounterSubject hasCounterWithNameAndTagsThat(final String name, final String... tags) {
    Truth.assertWithMessage("expected monitoringManager to not be null").that(this.monitoringManager).isNotNull();

    return assertAbout(counters()).that(
        monitoringManager.registry().counter(name, tags)
    );
  }

  /**
   * Begins an assert using a given {@link MonitoringManager}.
   *
   * @param subject The actual subject to inspect.
   * @return the subject used to write assertions about the metrics within the monitoring manager.
   */
  public static MonitoringManagerSubject assertThat(@Nullable final MonitoringManager subject) {
    return assertAbout(monitoringManagers()).that(subject);
  }

  /**
   * Static method for getting the subject factory (for use with assertAbout()).
   *
   * @return the subject factory (for use with assertAbout())
   */
  public static Subject.Factory<MonitoringManagerSubject, MonitoringManager> monitoringManagers() {
    return MonitoringManagerSubject::new;
  }

}
