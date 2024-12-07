package dev.apres.scaffolding.db.dynamodb;

import static com.google.common.truth.Truth.assertAbout;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.BooleanSubject;
import com.google.common.truth.FailureMetadata;
import com.google.common.truth.IntegerSubject;
import com.google.common.truth.IterableSubject;
import com.google.common.truth.StringSubject;
import com.google.common.truth.Subject;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument;

/**
 * The EnhancedDocumentSubject is used to write assertions about specific items within a DynamoDb table.
 */
public final class EnhancedDocumentSubject extends Subject {

  /**
   * The actual document to inspect.
   */
  private final EnhancedDocument actual;

  /**
   * Creates an instance of a EnhancedDocumentSubject.
   *
   * @param failureMetadata The failure metadata.
   * @param subject The actual document to inspect.
   */
  private EnhancedDocumentSubject(final FailureMetadata failureMetadata, @Nullable final EnhancedDocument subject) {
    super(failureMetadata, subject);
    this.actual = subject;
  }

  /**
   * Creates a {@link StringSubject} used to evaluate a given {@link String} property of a DynamoDb {@link EnhancedDocument}.
   *
   * @param name The name of the property to inspect.
   * @return the {@link StringSubject} for the given property.
   */
  public StringSubject getString(@Nonnull final String name) {
    return check(name).that(this.actual.getString(name));
  }

  /**
   * Creates a {@link IterableSubject} used to evaluate a given {@link java.util.List} property of a DynamoDb {@link EnhancedDocument}.
   *
   * @param name The name of the property to inspect.
   * @return the {@link StringSubject} for the given property.
   */
  public <T> IterableSubject getList(@Nonnull final String name, @Nonnull final EnhancedType<T> type) {
    return check(name).that(this.actual.getList(name, type));
  }

  /**
   * Creates a {@link IntegerSubject} used to evaluate a given {@link String} property of a DynamoDb {@link EnhancedDocument}.
   *
   * @param name The name of the property to inspect.
   * @return the {@link IntegerSubject} for the given property.
   */
  public IntegerSubject getInteger(@Nonnull final String name) {
    return check(name).that(this.actual.getNumber(name).intValue());
  }

  /**
   * Creates a {@link BooleanSubject} used to evaluate a given {@link String} property of a DynamoDb {@link EnhancedDocument}.
   *
   * @param name The name of the property to inspect.
   * @return the {@link BooleanSubject} for the given property.
   */
  public BooleanSubject getBoolean(@Nonnull final String name) {
    return check(name).that(this.actual.getBoolean(name));
  }

  /**
   * Begins an assert using a given EnhancedDocument.
   *
   * @param table The actual document to inspect.
   * @return the subject used to write assertions about a document within the table.
   */
  public static EnhancedDocumentSubject assertThat(@Nullable final EnhancedDocument table) {
    return assertAbout(document()).that(table);
  }

  /**
   * Static method for getting the subject factory (for use with assertAbout()).
   *
   * @return the subject factory (for use with assertAbout())
   */
  public static Factory<EnhancedDocumentSubject, EnhancedDocument> document() {
    return EnhancedDocumentSubject::new;
  }

}
