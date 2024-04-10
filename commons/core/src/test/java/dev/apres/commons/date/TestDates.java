package dev.apres.scaffolding.date;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

public interface TestDates {

  ZoneId EST = TimeZone.getTimeZone("EST").toZoneId();
  long EPOCH_MS = 1_234_567_890_123L;
  String MOCK_DATE = "2009-02-13T23:31:30.123Z";
  ZonedDateTime MOCK_ZDT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(EPOCH_MS), Dates.DEFAULT_TIME_ZONE);
  Clock CLOCK = Clock.fixed(Instant.ofEpochMilli(EPOCH_MS), Dates.DEFAULT_TIME_ZONE);
  Dates DATES = new Dates(CLOCK);

  TimeZone SYSTEM_DEFAULT_ZONE = TimeZone.getDefault();

  @BeforeAll
  static void beforeAllDates() throws Exception {
    TimeZone.setDefault(TimeZone.getTimeZone(Dates.DEFAULT_TIME_ZONE));
  }

  @AfterAll
  static void afterAllDates() throws Exception {
    TimeZone.setDefault(SYSTEM_DEFAULT_ZONE);
  }

}
