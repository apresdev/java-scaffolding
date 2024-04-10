package dev.apres.scaffolding.serde.jackson.deserializer;

import dev.apres.scaffolding.serde.Deserializer.SerializedInput;

public interface JacksonBinaryDeserializer<I extends SerializedInput> extends JacksonDeserializer<I> {}
