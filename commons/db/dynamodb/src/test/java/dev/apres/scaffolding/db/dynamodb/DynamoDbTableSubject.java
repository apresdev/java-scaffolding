package dev.apres.scaffolding.db.dynamodb;

import static com.google.common.truth.Truth.assertAbout;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.FailureMetadata;
import com.google.common.truth.Subject;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument;

/**
 * The DynamoDbTableSubject is used to write assertions about the presence of items in an actual DynamoDb table.
 *
 * <p>For example, this can be used to ensure that either an item does or does not exist in a given table, or via the
 * {@link EnhancedDocumentSubject}, to check the actual values of items within a given dynamoDb table.</p>
 */
public final class DynamoDbTableSubject extends Subject {

  /**
   * The actual table to inspect.
   */
  private final DynamoDbTable<EnhancedDocument> actual;

  /**
   * Creates an instance of a DynamoDbTableSubject.
   *
   * @param failureMetadata The failure metadata.
   * @param subject The actual table to inspect.
   */
  private DynamoDbTableSubject(final FailureMetadata failureMetadata, @Nullable final DynamoDbTable<EnhancedDocument> subject) {
    super(failureMetadata, subject);
    this.actual = subject;
  }

  /**
   * Creates an EnhancedDocumentSubject subject by retrieving the document from the actual table using the given partition key and sort key.
   *
   * <p>Note, if the item does not exist then the document will be null.  As such {@code item(pk,sk).isNull()} can be used to check if an item does
   * not exist in a given DynamoDb table.</p>
   *
   * @param partitionKey The partition key for the item.
   * @param sortKey The sort key for the item.
   * @return the EnhancedDocumentSubject used to evaluate the item that was, potentially, found using the given parition key and sort key.
   */
  public EnhancedDocumentSubject item(@Nonnull final String partitionKey, @Nonnull final String sortKey) {
    final var document = this.actual.getItem(
        Key.builder()
            .partitionValue(partitionKey)
            .sortValue(sortKey)
            .build()
    );

    return EnhancedDocumentSubject.assertThat(document);
  }

  /**
   * Begins an assert using a given DynamoDb Table.
   *
   * @param table The actual table to inspect.
   * @return the subject used to write assertions about the items within the table.
   */
  public static DynamoDbTableSubject assertThat(@Nullable final DynamoDbTable<EnhancedDocument> table) {
    return assertAbout(table()).that(table);
  }

  /**
   * Static method for getting the subject factory (for use with assertAbout()).
   *
   * @return the subject factory (for use with assertAbout())
   */
  public static Subject.Factory<DynamoDbTableSubject, DynamoDbTable<EnhancedDocument>> table() {
    return DynamoDbTableSubject::new;
  }

}
