package dev.apres.scaffolding.date;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.TimeZone;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.DatesModule.SystemTimeZoneModule;
import dev.apres.scaffolding.test.BaseTest;

class DatesModuleTest extends BaseTest implements TestDates {

  private TimeZone defaultTimeZone;

  @BeforeEach
  void beforeEach() throws Exception {
    defaultTimeZone = TimeZone.getDefault();
  }

  @AfterEach
  void afterEach() throws Exception {
    TimeZone.setDefault(defaultTimeZone);
  }

  @Test
  void testDefaultDates() throws Exception {
    Dates dates = DatesModule.provideDates(Optional.empty(), Optional.empty());
    Truth.assertThat(getField(dates, Clock.class)).isSameInstanceAs(Clock.systemUTC());
    Truth.assertThat(getField(dates, ZoneId.class)).isSameInstanceAs(Dates.DEFAULT_TIME_ZONE);
    Truth.assertThat(TimeZone.getDefault()).isEqualTo(TimeZone.getTimeZone(Dates.DEFAULT_TIME_ZONE));
  }

  @Test
  void testCustomDates() throws Exception {
    Clock clock = Clock.fixed(Instant.ofEpochMilli(EPOCH_MS), Dates.DEFAULT_TIME_ZONE);
    ZoneId timeZone = ZoneId.of("-05:00");
    Dates dates = DatesModule.provideDates(Optional.of(clock), Optional.of(timeZone));
    Truth.assertThat(getField(dates, Clock.class)).isSameInstanceAs(clock);
    Truth.assertThat(getField(dates, ZoneId.class)).isSameInstanceAs(timeZone);
    Truth.assertThat(TimeZone.getDefault()).isEqualTo(TimeZone.getTimeZone(timeZone));
  }

  @Test
  void testSystemTimeZone() throws Exception {
    Truth.assertThat(SystemTimeZoneModule.provideSystemTimeZone()).isEqualTo(defaultTimeZone.toZoneId());
  }

}
