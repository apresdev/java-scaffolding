package dev.apres.scaffolding.serde;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.serde.Deserializer.ByteSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.test.TestModelObject;
import dev.apres.scaffolding.type.TypeWrapper;

public interface TestSerializable<T> extends TestModelObject<T> {

  Serde serde();

  String serialized();

  default TypeWrapper deserializeAs() {
    return TypeWrapper.of(inferTestedClass());
  }

  default DeserializationContext deserializationContext() {
    return DeserializationContext.of(deserializeAs());
  }

  default SerializationContext serializationContext() {
    return SerializationContext.of();
  }

  @Test
  default void testSerialized() throws Exception {
    // we don't want to directly compare the expected serialized string with the actual serialized string, there could be differences that don't
    // matter, like order of keys, whitespaces, ...
    // instead, deserialize the expected string, and make sure it matches the instance
    T instance = instances().instance1();
    Serde serde = serde();
    T deserialized = serde.deserialize(new StringSerializedInput(serialized()), deserializationContext());
    try {
      Truth.assertWithMessage("Deserialization of the expected serialized string should create an object equals to instance1")
          .that(deserialized)
          .isEqualTo(instance);
    } catch (AssertionError e) {
      throw new AssertionError(
          Messages.format("instance1 serializes to:\n{}", serde.serialize(instance, SerializationContext.of().withPretty(true)).asString()),
          e
      );
    }
  }

  @Test
  default void testAllInstancesCanBeSerializedAndDeserialized() throws Exception {
    Serde serde = serde();
    for (T instance : instances().allInstances()) {
      byte[] serialized = serde.serialize(instance, serializationContext()).asBytes();
      T deserialized = serde.deserialize(new ByteSerializedInput(serialized), deserializationContext());
      Truth.assertThat(deserialized).isEqualTo(instance);
    }
  }

}
