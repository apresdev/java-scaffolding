package dev.apres.scaffolding.cloud.aws;

import static org.mockito.ArgumentMatchers.argThat;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.mockito.ArgumentMatcher;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;

/**
 * StaticCredentialsMatcher is used to verify AwsCredentialsProvider arguments, for example, to verify that a builder was called with a given set of
 * credentials.
 */
public final class StaticCredentialsMatcher implements ArgumentMatcher<AwsCredentialsProvider> {

  /**
   * The expected Access Key.
   */
  @Nonnull
  private final String accessKey;

  /**
   * The expected Secret Key.
   */
  @Nonnull
  private final String secretKey;

  /**
   * Creates an instance of a StaticCredentialsMatcher.
   *
   * @param accessKey The expected Access Key.
   * @param secretKey The expected Secret Key.
   */
  private StaticCredentialsMatcher(@Nonnull final String accessKey, @Nonnull final String secretKey) {
    this.accessKey = accessKey;
    this.secretKey = secretKey;
  }

  @Override
  public boolean matches(@Nonnull final AwsCredentialsProvider awsCredentialsProvider) {

    Truth.assertWithMessage("credentials provider should be instance of StaticCredentialsProvider")
        .that(awsCredentialsProvider)
        .isInstanceOf(StaticCredentialsProvider.class);

    final var staticCredentialsProvider = (StaticCredentialsProvider) awsCredentialsProvider;
    final var credentials = staticCredentialsProvider.resolveCredentials();

    Truth.assertWithMessage("credentials should be instance of AwsBasicCredentials")
        .that(credentials)
        .isInstanceOf(AwsBasicCredentials.class);

    final var awsAwsBasicCredentials = (AwsBasicCredentials) credentials;

    Truth.assertWithMessage("accessKeyId should match expected accessKey")
        .that(awsAwsBasicCredentials.accessKeyId())
        .isEqualTo(accessKey);

    Truth.assertWithMessage("secretAccessKey should match expected secretKey")
        .that(awsAwsBasicCredentials.secretAccessKey())
        .isEqualTo(secretKey);

    return true;
  }

  /**
   * Creates a new AwsCredentialsProvider that can be passed to a mock verifier.
   *
   * @param accessKey The expected Access Key.
   * @param secretKey The expected Secret Key.
   * @return An instance of an {@link AwsCredentialsProvider} that acts as an {@link ArgumentMatcher} for an {@link AwsCredentialsProvider} argument.
   */
  public static AwsCredentialsProvider basicCredentials(@Nonnull final String accessKey, @Nonnull final String secretKey) {
    return argThat(new StaticCredentialsMatcher(accessKey, secretKey));
  }

}
