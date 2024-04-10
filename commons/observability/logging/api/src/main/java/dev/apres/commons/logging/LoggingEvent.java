package dev.apres.scaffolding.logging;

import java.time.ZonedDateTime;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.slf4j.event.Level;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.pubsub.Event;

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
