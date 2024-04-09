package dev.apres.scaffolding.date;

import java.time.Clock;
import java.time.ZoneId;
import java.util.Optional;
import javax.inject.Singleton;

import dagger.BindsOptionalOf;
import dagger.Module;
import dagger.Provides;

@Module
public interface DatesModule {

  @BindsOptionalOf
  Clock bindOptionalClock();

  @BindsOptionalOf
  ZoneId bindOptionalTimeZone();

  @Provides
  @Singleton
  static Dates provideDates(Optional<Clock> clock, Optional<ZoneId> timeZone) {
    return new Dates(clock.orElse(Clock.systemUTC()), timeZone.orElse(Dates.DEFAULT_TIME_ZONE), true);
  }

  /**
   * Module to use the system's default time zone, either defaulting to the system's time zone, or set with the {@code user.timezone} system
   * property.
   */
  @Module
  interface SystemTimeZoneModule {

    @Provides
    @Singleton
    static ZoneId provideSystemTimeZone() {
      return ZoneId.systemDefault();
    }

  }

}
