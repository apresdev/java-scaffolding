package io.lavyzon.commons.date;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;

@Module
public interface TestDatesModule extends TestDates {

  @Provides
  @Singleton
  static Dates provideMockDates() {
    return DATES;
  }

}
