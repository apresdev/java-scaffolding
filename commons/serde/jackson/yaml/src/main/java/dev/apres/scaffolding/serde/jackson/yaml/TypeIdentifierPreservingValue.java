package dev.apres.scaffolding.serde.jackson.yaml;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * Marker interface to use for deserialization into a generic values (primitive, list or map), where some of the values may have type identifier
 * information expressed using a YAML tag, which wouldn't be preserved otherwise.
 */
@JsonDeserialize(using = TypeIdentifierPreservingDeserializer.class)
public interface TypeIdentifierPreservingValue {}
