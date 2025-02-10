package dev.apres.scaffolding.db.table;

import static org.junit.jupiter.api.Assertions.assertThrows;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.db.InvalidItemException;
import dev.apres.scaffolding.lifecycle.Dependency.Status;
import dev.apres.scaffolding.model.validation.ValidationError;
import dev.apres.scaffolding.model.validation.ValidationProvider;
import dev.apres.scaffolding.model.validation.ValidationResult;
import dev.apres.scaffolding.model.validation.Validator;
import dev.apres.scaffolding.test.BaseTest;

class ValidatingTableConnectorTest extends BaseTest implements TestDelegateTableDbConnector {

  @Mock
  ValidationProvider validationProvider;

  @Mock
  Validator<?> validator;

  @Mock
  TestModelInput input;
  @Mock
  TableKey collection;

  @Override
  public DelegatedTableConnector delegateTo(@Nonnull final TableDbConnector connector) {
    return new ValidatingTableConnector(connector, validationProvider);
  }

  @BeforeEach
  void setUp() {
    doReturn(ValidationResult.success()).when(validator).validate(any());
    doReturn(validator).when(validationProvider).provide(any());
  }

  @Test
  void testCreateValidationError() {

    final var delegate = mock(TableDbConnector.class);
    final var harness = delegateTo(delegate);

    final var validationError = ValidationError.from("foo");
    doReturn(ValidationResult.failure(validationError)).when(validator).validate(any());
    final var cause = assertThrows(
        InvalidItemException.class,
        () -> harness.create(TestModel.class, collection, TestModelInput.class, input, TableDbConnector::defaultIdentifier)
    );

    Truth.assertThat(cause.validationErrors()).containsExactly(validationError);
  }

  @Test
  void testUpdateValidationError() {

    final var delegate = mock(TableDbConnector.class);
    final var harness = delegateTo(delegate);

    final var validationError = ValidationError.from("foo");
    doReturn(ValidationResult.failure(validationError)).when(validator).validate(any());
    final var cause = assertThrows(
        InvalidItemException.class,
        () -> harness.update(TestModel.class, "", collection, TestModelInput.class, input)
    );

    Truth.assertThat(cause.validationErrors()).containsExactly(validationError);
  }

  @Test
  void testUpsertValidationError() {

    final var delegate = mock(TableDbConnector.class);
    final var harness = delegateTo(delegate);

    final var validationError = ValidationError.from("foo");
    doReturn(ValidationResult.failure(validationError)).when(validator).validate(any());
    final var cause = assertThrows(
        InvalidItemException.class,
        () -> harness.upsert(TestModel.class, "foo", collection, TestModelInput.class, input)
    );

    Truth.assertThat(cause.validationErrors()).containsExactly(validationError);
  }

  @Test
  void testCheck() throws Exception {
    final var delegate = mock(TableDbConnector.class);
    final var harness = delegateTo(delegate);
    final var status = new Status(TableDbConnector.class, "delegate", true);
    when(delegate.check()).thenReturn(status);
    Truth.assertThat(harness.check()).isSameInstanceAs(status);
  }

}
