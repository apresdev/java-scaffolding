package dev.apres.scaffolding.date;

import static com.google.common.truth.Truth.assertAbout;

import java.time.ZonedDateTime;
import javax.annotation.Nullable;

import com.google.common.truth.FailureMetadata;
import com.google.common.truth.Subject;
import com.google.common.truth.Truth;

public final class ZonedDateTimeSubject extends Subject {

  /**
   * The actual subject to inspect.
   */
  private final ZonedDateTime actual;

  /**
   * Creates an instance of a ZonedDateTimeSubject.
   *
   * @param failureMetadata The failure metadata.
   * @param subject The actual subject to inspect.
   */
  private ZonedDateTimeSubject(final FailureMetadata failureMetadata, @Nullable final ZonedDateTime subject) {
    super(failureMetadata, subject);
    this.actual = subject;
  }

  public void isEqualTo(@Nullable final ZonedDateTime target) {

    if (actual == null) {
      Truth.assertThat(target)
          .isNull();
      return;
    }

    Truth.assertThat(target)
        .isNotNull();

    Truth.assertWithMessage("should have same date-time")
        .that(target.toLocalDateTime())
        .isEqualTo(actual.toLocalDateTime());

    Truth.assertWithMessage("should have same time zone offset")
        .that(target.getOffset())
        .isEqualTo(actual.getOffset());

  }

  /**
   * Begins an assert using a given {@link ZonedDateTime}.
   *
   * @param subject The actual subject to inspect.
   * @return the subject used to write assertions about the items within the table.
   */
  public static ZonedDateTimeSubject assertThat(@Nullable final ZonedDateTime subject) {
    return assertAbout(zonedDateTimes()).that(subject);
  }

  /**
   * Static method for getting the subject factory (for use with assertAbout()).
   *
   * @return the subject factory (for use with assertAbout())
   */
  public static Subject.Factory<ZonedDateTimeSubject, ZonedDateTime> zonedDateTimes() {
    return ZonedDateTimeSubject::new;
  }

}
