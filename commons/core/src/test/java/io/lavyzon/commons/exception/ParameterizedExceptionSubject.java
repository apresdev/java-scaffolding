package io.lavyzon.commons.exception;

import javax.annotation.Nonnull;

import com.google.common.truth.FailureMetadata;
import com.google.common.truth.StringSubject;
import com.google.common.truth.Subject;
import com.google.common.truth.Truth;

import io.lavyzon.commons.message.Message;
import io.lavyzon.commons.message.UserMessage;

public final class ParameterizedExceptionSubject extends Subject {

  private final ParameterizedException actual;

  private ParameterizedExceptionSubject(FailureMetadata metadata, @Nonnull ParameterizedException actual) {
    super(metadata, actual);
    this.actual = actual;
  }

  public StringSubject hasUserMessageThat() {
    Message message = actual.message();
    Truth.assertThat(message).isInstanceOf(UserMessage.class);
    return Truth.assertThat(message.message());
  }

  public static ParameterizedExceptionSubject assertThat(@Nonnull ParameterizedException ex) {
    return Truth.assertAbout(ParameterizedExceptionSubject::new).that(ex);
  }

}
