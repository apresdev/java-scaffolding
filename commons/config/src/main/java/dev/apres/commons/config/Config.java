package dev.apres.scaffolding.config;

import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;
import dev.apres.scaffolding.model.annotation.Model.Transient;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.pubsub.NotifyOnChangedValuePublisher;
import dev.apres.scaffolding.pubsub.Publisher;
import dev.apres.scaffolding.pubsub.Subscriber;

/**
 * Marker interface for a model object holding configuration data, able to notify subscribers when the configuration is changed.
 */
public interface Config extends PropertyBasedObject<Config>, Publisher<ConfigChangedEvent> {

  /**
   * Do not use.
   *
   * @deprecated internal API only, use {@link #register(Subscriber)} to subscribe to config change events
   */
  @Nonnull
  @Property(usage = PropertyUsage.NONE)
  @Transient
  @Deprecated
  default AtomicReference<NotifyOnChangedValuePublisher<Config, ConfigChangedEvent>> publisher() {
    // using an atomic reference so that we can update the publisher if needed, without having to create a new instance of the config
    return new AtomicReference<>(new NotifyOnChangedValuePublisher<>(this));
  }

  @Override
  default void register(@Nonnull Subscriber<ConfigChangedEvent> subscriber) {
    publisher().get().register(subscriber);
  }

}
