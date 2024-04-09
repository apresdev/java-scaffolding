package dev.apres.commons.pubsub;

import javax.annotation.Nonnull;

public record ValueChangedEvent<V>(@Nonnull V newValue) implements Event {}
