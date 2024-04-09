package dev.apres.commons.serde.jackson.deserializer;

import dev.apres.commons.serde.Deserializer.SerializedInput;

public interface JacksonBinaryDeserializer<I extends SerializedInput> extends JacksonDeserializer<I> {}
