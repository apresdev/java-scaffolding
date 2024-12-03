package dev.apres.scaffolding.blob.s3;

import java.util.List;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/**
 * Restrictions related to S3 resources.
 */
public final class S3Restrictions {

  /**
   * The list of invalid prefixes.
   */
  private static final List<String> INVALID_PREFIXES = List.of("xn--", "sthree-", "sthree-configurator", "amzn-s3-demo-");
  /**
   * The list of invalid suffixes.
   */
  private static final List<String> INVALID_SUFFIXES = List.of("-s3alias", "--ol-s3", ".mrap", "--x-s3");
  /**
   * A regex that looks for IP-like strings. Note this matches any string that has four 1-3 digit integers separated by ".".  This will match some
   * non-IPv4 addresses (like 333.333.333.333), however that is sufficient for our use case.
   */
  private static final Pattern IP_LIKE_PATTERN = Pattern.compile("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}");
  /**
   * The hyphen "-" character.
   */
  private static final String HYPHEN = "-";
  /**
   * The dot "." character.
   */
  private static final String DOT = ".";
  /**
   * The S# bucket name restrictions.
   */
  private static final String BUCKET_NAME_REGEX = "^[" + DOT + "a-z0-9" + HYPHEN + "]{3,63}$";
  /**
   * The compiles pattern for matching DynamoDb table names.
   */
  private static final Pattern BUCKET_NAME_PATTERN = Pattern.compile(BUCKET_NAME_REGEX);

  /**
   * Hide the constructor of this utility class.
   */
  private S3Restrictions() {
    throw new AssertionError();
  }

  /**
   * Validates as S3 bucket name.
   *
   * <ul>
   *   <li>Bucket names must be between 3 (min) and 63 (max) characters long.</li>
   *   <li>Bucket names can consist only of lowercase letters, numbers, dots (.), and hyphens (-).</li>
   *   <li>Bucket names must begin and end with a letter or number.</li>
   *   <li>Bucket names must not contain two adjacent periods.</li>
   *   <li>Bucket names must not be formatted as an IP address (for example, 192.168.5.4).</li>
   *   <li>Bucket names must not start with the prefix xn--.</li>
   *   <li>Bucket names must not start with the prefix sthree-.</li>
   *   <li>Bucket names must not start with the prefix sthree-configurator.</li>
   *   <li>Bucket names must not start with the prefix amzn-s3-demo-.</li>
   *   <li>Bucket names must not end with the suffix -s3alias.</li>
   *   <li>Bucket names must not end with the suffix --ol-s3.</li>
   *   <li>Bucket names must not end with the suffix .mrap.</li>
   *   <li>Bucket names must not end with the suffix --x-s3.</li>
   * </ul>
   *
   * <p>See: <a href="https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucketnamingrules.html">General purpose bucket naming rules</a>
   *
   * @param bucket The bucket name to be validated.
   */
  public static void bucketName(@Nonnull final String bucket) {
    Check.notNull(bucket, "bucket");

    Check.that(BUCKET_NAME_PATTERN.matcher(bucket).matches())
        .otherwise(
            () -> SimpleMessage.of(
                "S3 bucket names must be between 3 and 63 characters long, and can contain only lower-case characters, numbers, periods, and dashes"
            )
        );

    Check.that(!IP_LIKE_PATTERN.matcher(bucket).matches())
        .otherwise(
            () -> SimpleMessage.of(
                "Bucket names must not be formatted as an IP address (for example, 192.168.5.4)."
            )
        );

    Check.that(!bucket.startsWith(HYPHEN) && !bucket.startsWith(DOT) && !bucket.endsWith(HYPHEN) && !bucket.endsWith(DOT))
        .otherwise(
            () -> SimpleMessage.of(
                "Bucket names must begin and end with a letter or number."
            )
        );

    Check.that(!bucket.contains(DOT + DOT))
        .otherwise(
            () -> SimpleMessage.of(
                "Bucket names must not contain two adjacent periods."
            )
        );

    INVALID_PREFIXES.forEach(
        prefix -> Check.that(!bucket.startsWith(prefix))
            .otherwise(
                () -> SimpleMessage.of("Bucket names must not start with {}.", prefix)
            )
    );

    INVALID_SUFFIXES.forEach(
        suffix -> Check.that(!bucket.endsWith(suffix))
            .otherwise(
                () -> SimpleMessage.of("Bucket names must not end with {}.", suffix)
            )
    );

  }

}
