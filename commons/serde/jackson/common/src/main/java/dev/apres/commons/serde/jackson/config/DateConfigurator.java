package dev.apres.scaffolding.serde.jackson.config;

import java.text.SimpleDateFormat;
import java.util.TimeZone;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.cfg.MapperBuilder;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.date.Dates;

@Singleton
/* default */ class DateConfigurator implements JacksonConfigurator {

  @Inject
  /* default */ DateConfigurator() {
    super();
  }

  @Override
  @Nonnull
  public MapperBuilder<?, ?> configure(@Nonnull MapperBuilder<?, ?> builder) {
    // always write dates as a formatted date, not a timestamp
    return builder.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        // set default date/time format and timezone
        .defaultDateFormat(new SimpleDateFormat(Dates.ISO8601_MS_PATTERN, Defaults.DEFAULT_LOCALE))
        .defaultTimeZone(TimeZone.getTimeZone(Dates.DEFAULT_TIME_ZONE));
  }

}
