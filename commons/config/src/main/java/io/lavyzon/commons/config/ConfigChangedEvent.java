package io.lavyzon.commons.config;

import io.lavyzon.commons.pubsub.Event;

/**
 * An {@link Event} tracking a change in configuration.
 *
 * @param update the new configuration
 * @param properties the properties that were modified from the previous version of the configuration
 */
public record ConfigChangedEvent(Config update, Iterable<String> properties) implements Event {}
