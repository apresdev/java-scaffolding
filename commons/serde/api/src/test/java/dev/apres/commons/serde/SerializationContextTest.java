package dev.apres.scaffolding.serde;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.immutable.TestImmutable;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.TypeWrapper;

class SerializationContextTest extends BaseTest implements TestImmutable<SerializationContext> {

  private SerializationContext context;

  @BeforeEach
  void beforeEach() throws Exception {
    context = SerializationContext.of();
  }

  @Override
  public InstanceWrapper<SerializationContext> instances() {
    return new InstanceWrapper<>(
        SerializationContext::of,
        SerializationContext.of(TypeWrapper.of(List.class, String.class))
    );
  }

  @Override
  public Flags flags() {
    return TestImmutable.super.flags().alwaysValid();
  }

  @Test
  void testDateTimeFormatter() throws Exception {
    assertContext(
        Dates.DEFAULT_FORMATTER,
        DateTimeFormatter.ISO_DATE_TIME,
        SerializationContext::dateTimeFormatter,
        SerializationContext::withDateTimeFormatter
    );
  }

  @Test
  void testTimeZone() throws Exception {
    assertContext(Dates.DEFAULT_TIME_ZONE, ZoneId.of("-05:00"), SerializationContext::timeZone, SerializationContext::withTimeZone);
  }

  @Test
  void testIncludeNulls() throws Exception {
    assertContext(false, true, SerializationContext::includeNulls, SerializationContext::withIncludeNulls);
  }

  @Test
  void testPretty() throws Exception {
    assertContext(false, true, SerializationContext::pretty, SerializationContext::withPretty);
  }

  @Test
  void testCloseStream() throws Exception {
    assertContext(true, false, SerializationContext::closeStream, SerializationContext::withCloseStream);
  }

  private <T> void assertContext(
      T value,
      T newValue,
      Function<SerializationContext, T> get,
      BiFunction<SerializationContext, T, SerializationContext> set
  ) {
    Truth.assertThat(get.apply(context)).isEqualTo(value);
    SerializationContext newContext = set.apply(context, newValue);
    Truth.assertThat(newContext).isNotSameInstanceAs(context);
    Truth.assertThat(get.apply(newContext)).isEqualTo(newValue);
    Truth.assertThat(get.apply(context)).isEqualTo(value);
  }

}
