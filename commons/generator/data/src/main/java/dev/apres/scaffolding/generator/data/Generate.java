package dev.apres.scaffolding.generator.data;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.github.javafaker.Faker;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;
import com.mifmif.common.regex.Generex;
import com.thedeanda.lorem.Lorem;
import com.thedeanda.lorem.LoremIpsum;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;

/**
 * The collection of scalar generator functions.
 */
@SuppressWarnings("PMD.TooManyMethods")
public class Generate {

  /**
   * The average word length in the lorum generator.
   */
  private static final double AVERAGE_WORD_LENGTH = 7.0;
  private static final int MAX_UNIQUE_ATTEMPTS = 1_000;
  public static final String CHOICES = "choices";
  /**
   * The random number generator.
   */
  @VisibleForTesting
  final Random random;
  /**
   * The faker used to generate random values.
   */
  private final Faker faker;
  /**
   * Used to generate random strings.
   */
  private final Lorem lorem;

  /**
   * Creates an instance of a Generate using a preset seed.
   *
   * @param seed the initial seed
   */
  public Generate(final long seed) {
    random = new Random(seed);
    faker = Faker.instance(random);
    lorem = new LoremIpsum(random);
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // String generators
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Nonnull
  public String string() {
    return string(null, null);
  }

  @Nonnull
  public String string(@Nullable final Integer maxLength) {
    return string(maxLength, null);
  }

  @Nonnull
  public String string(@Nullable final Integer maxLength, @Nullable final Integer minLength) {
    final int min = Default.as(minLength, 0);
    final int max = Default.as(maxLength, 256);

    Check.that(max >= min)
        .otherwise(() -> SimpleMessage.of("maxLength [{}] must be greater than or equal to minLength [{}]", max, min));

    // Note, this might not be optimal, as it could, in theory, loop forever; however, statistically this is nearly impossible.
    // The average word length in the current version of the lorum generator is 7.7 characters, and we are using 7 as the expected, so we should
    // normally generate values within the expected size in only a few attempts.
    String generated;
    do {
      generated = generateWords(min, random.nextInt(min, max + 1));
    } while (generated.length() < min || generated.length() > max);

    return generated;
  }

  @Nonnull
  public String pattern(@Nonnull final String pattern) {
    Check.notNull(pattern, "pattern");
    return new Generex(pattern, random).random();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Format generators
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Nonnull
  public ZonedDateTime dateTime() {
    return ZonedDateTime.ofInstant(faker.date().birthday().toInstant(), ZoneId.systemDefault());
  }

  @Nonnull
  public LocalDate date() {
    return LocalDate.ofInstant(faker.date().birthday().toInstant(), ZoneId.systemDefault());
  }

  @Nonnull
  public LocalTime time() {
    return LocalTime.ofInstant(faker.date().birthday().toInstant(), ZoneId.systemDefault());
  }

  @Nonnull
  public String email() {
    return faker.internet().emailAddress();
  }

  @Nonnull
  public UUID uuid() {
    return UUID.randomUUID();
  }

  @Nonnull
  public URI uri() {
    return URI.create(faker.internet().url());
  }

  @Nonnull
  public String hostname() {
    return faker.internet().domainName();
  }

  @Nonnull
  public String ipv4() {
    return faker.internet().ipV4Address();
  }

  @Nonnull
  public String ipv6() {
    return faker.internet().ipV6Address();
  }

  @Nonnull
  public String ipAddress() {
    return random.nextBoolean() ? ipv4() : ipv6();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Number generators
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Nonnull
  public BigInteger integer() {
    return integer(null, null, null);
  }

  @Nonnull
  public BigInteger integer(@Nullable final Long maximum) {
    return integer(maximum, null, null);
  }

  @Nonnull
  public BigInteger integer(@Nullable final Long maximum, @Nullable final Long minimum) {
    return integer(maximum, minimum, null);
  }

  @Nonnull
  public BigInteger integer(@Nullable final Long maximum, @Nullable final Long minimum, @Nullable final Long multipleOf) {
    final var multiple = Default.as(multipleOf, 1L);
    final var min = Default.as(minimum, Long.MIN_VALUE) / multiple;
    final var max = Default.as(maximum, Long.MAX_VALUE - 1) / multiple;

    Check.that(max >= min)
        .otherwise(() -> SimpleMessage.of("maximum [{}] must be greater than or equal to minimum [{}]", max, min));

    return BigInteger.valueOf(random.nextLong(min, max + 1) * multiple);
  }

  @Nonnull
  public Double decimal() {
    return decimal(null, null);
  }

  @Nonnull
  public Double decimal(@Nullable final Double maximum) {
    return decimal(maximum, null);
  }

  @Nonnull
  public Double decimal(@Nullable final Double maximum, @Nullable final Double minimum) {
    final var min = Default.as(minimum, Double.MIN_VALUE);
    final var max = Default.as(maximum, Double.MAX_VALUE);

    Check.that(max >= min)
        .otherwise(() -> SimpleMessage.of("maximum [{}] must be greater than or equal to minimum [{}]", max, min));

    return random.nextDouble(min, max);
  }

  @Nonnull
  public Double decimal(@Nullable final Double maximum, @Nullable final Double minimum, @Nullable final Double multipleOf) {
    final var multiple = Default.as(multipleOf, 1.0);

    final var min = (int) (Optional.ofNullable(minimum)
        .map(x -> x / multiple)
        .map(Double::intValue))
        .orElse(Integer.MIN_VALUE);

    final var max = (int) (Optional.ofNullable(maximum)
        .map(x -> x / multiple)
        .map(Double::intValue))
        .orElse(Integer.MAX_VALUE - 1);

    Check.that(max >= min)
        .otherwise(() -> SimpleMessage.of("maximum [{}] must be greater than or equal to minimum [{}]", max, min));

    return BigDecimal.valueOf(random.nextInt(min, max + 1))
        .multiply(BigDecimal.valueOf(multiple))
        .doubleValue();
  }

  @Nonnull
  public Boolean bool() {
    return random.nextBoolean();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Randomly select from collections.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Nonnull
  public <T> T getRandom(@Nonnull final Collection<T> choices) {
    Check.notNull(choices, CHOICES);
    return Iterables.get(choices, random.nextInt(choices.size()));
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Boolean generators
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

  @SafeVarargs
  @Nonnull
  public final <T> T getRandom(@Nonnull final T... choices) {
    Check.notNull(choices, CHOICES);

    return choices[random.nextInt(choices.length)];
  }

  @Nonnull
  public <K, V> K getRandomKey(@Nonnull final Map<K, V> choices) {
    Check.notNull(choices, CHOICES);
    return getRandom(choices.keySet());
  }

  @Nonnull
  public <K, V> V getRandomValue(@Nonnull final Map<K, V> choices) {
    Check.notNull(choices, CHOICES);
    return getRandom(choices.values());
  }

  private String generateWords(final int minLength, final int maxLength) {
    final var minWords = (int) Math.ceil((double) minLength / AVERAGE_WORD_LENGTH);
    final var maxWords = (int) Math.ceil((double) maxLength / AVERAGE_WORD_LENGTH);

    return lorem.getWords(minWords, maxWords + 1);
  }

  /**
   * Creates a supplier that wraps a concrete supplier that ensures that every supplied value is unique.
   *
   * @param generator The supplier of generated values.
   * @param <T> The supplied value type.
   * @return a unique value.
   */
  @Nonnull
  public static <T> Supplier<T> unique(@Nonnull final Supplier<T> generator) {
    Check.notNull(generator, "generator");

    // Keep track of all observed values.
    final var observed = Sets.<T>newLinkedHashSet();

    return () -> {

      // Keep trying to generate a unique value.
      for (var i = 0; i < MAX_UNIQUE_ATTEMPTS; i++) {

        // Generate a new value.
        final var generated = generator.get();

        // Verify that we have not already generated this value.
        if (!observed.contains(generated)) {
          // Track the generated value and return it to the caller.
          observed.add(generated);
          return generated;
        }

        // Otherwise, then try again.

      }

      // We hit the max attempts without generating a unique value, throw an exception.
      throw new UniqueGeneratorException(
          Messages.format(
              "could not generate unique value, max attempts [{}] reached, key space size [{}]",
              MAX_UNIQUE_ATTEMPTS, observed.size()
          )
      );
    };

  }

}
