package dev.apres.scaffolding.db.dynamodb;

import java.util.regex.Pattern;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

public final class DynamoDbRestrictions {

  /**
   * The DynamoDb table name restrictions.
   *
   * <p>See: <a href="https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/HowItWorks.NamingRulesDataTypes.html#HowItWorks.NamingRules">
   * Supported data types and naming rules in Amazon DynamoDB
   * </a>
   */
  private static final String TABLE_NAME_REGEX = "^[.a-zA-Z0-9_-]{3,255}$";

  /**
   * The compiles pattern for matching DynamoDb table names.
   */
  private static final Pattern TABLE_NAME_PATTERN = Pattern.compile(TABLE_NAME_REGEX);

  /**
   * The invalid table name error message.
   */
  public static final String BAD_TABLE_NAME =
      "DynamoDb table names must be between 3 and 255 characters and must only contain alpha, numeric, underscore, hyphens, or dots";

  /**
   * Hide the constructor of this utility class.
   */
  private DynamoDbRestrictions() {
    throw new AssertionError();
  }

  /**
   * Validates a DynamoDb table name.
   *
   * <p>Table names and index names must be between 3 and 255 characters long, and can contain only the following characters:
   * <ul>
   *   <li>a-z</li>
   *   <li>A-Z</li>
   *   <li>0-9</li>
   *   <li>_ (underscore)</li>
   *   <li>- (dash)</li>
   *   <li>. (dot)</li>
   * </ul>
   *
   * @param table The table name to be validated.
   */
  public static void tableName(@Nonnull final String table) {
    Check.notNull(table, "table");
    Check.that(TABLE_NAME_PATTERN.matcher(table).matches())
        .otherwise(
            () -> SimpleMessage.of(
                BAD_TABLE_NAME
            )
        );
  }

}
