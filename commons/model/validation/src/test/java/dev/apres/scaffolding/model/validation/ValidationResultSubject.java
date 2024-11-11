package dev.apres.scaffolding.model.validation;

import static com.google.common.truth.Truth.assertAbout;

import javax.annotation.Nullable;

import com.google.common.truth.FailureMetadata;
import com.google.common.truth.IterableSubject;
import com.google.common.truth.Subject;
import com.google.common.truth.Truth;

public final class ValidationResultSubject extends Subject {

  /**
   * The actual subject to inspect.
   */
  private final ValidationResult actual;

  /**
   * Creates an instance of a ValidationResultSubject.
   *
   * @param failureMetadata The failure metadata.
   * @param subject The actual subject to inspect.
   */
  private ValidationResultSubject(final FailureMetadata failureMetadata, @Nullable final ValidationResult subject) {
    super(failureMetadata, subject);
    this.actual = subject;
  }

  public void isSuccess() {
    Truth.assertThat(actual).isNotNull();
    check("status").that(actual.status()).isTrue();
  }

  public void isFailure() {
    Truth.assertThat(actual).isNotNull();
    check("status").that(actual.status()).isFalse();
  }

  public IterableSubject hasErrorsThat() {
    Truth.assertThat(actual).isNotNull();
    check("status").that(actual.status()).isFalse();
    return check("errors").that(actual.errors());
  }

  /**
   * Begins an assert using a given {@link ValidationResult}.
   *
   * @param subject The actual subject to inspect.
   * @return the subject used to write assertions about the items within the table.
   */
  public static ValidationResultSubject assertThat(@Nullable final ValidationResult subject) {
    return assertAbout(validationResults()).that(subject);
  }

  /**
   * Static method for getting the subject factory (for use with assertAbout()).
   *
   * @return the subject factory (for use with assertAbout())
   */
  public static Subject.Factory<ValidationResultSubject, ValidationResult> validationResults() {
    return ValidationResultSubject::new;
  }

}
