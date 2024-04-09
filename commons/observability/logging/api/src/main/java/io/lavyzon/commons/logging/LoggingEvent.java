package io.lavyzon.commons.logging;

import java.time.ZonedDateTime;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.slf4j.event.Level;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.pubsub.Event;

@Model
public interface LoggingEvent extends Event {

  @Nonnull
  ZonedDateTime time();

  @Nonnull
  String logger();

  @Nonnull
  Level level();

  @Nonnull
  String message();

  @Nonnull
  String thread();

  @Nullable
  String thrown();

  @Nonnull
  Map<String, String> context();

}
