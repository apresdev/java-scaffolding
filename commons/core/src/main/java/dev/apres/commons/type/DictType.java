package dev.apres.scaffolding.type;

import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.util.Loop;

/**
 * {@link ValueType} to represent a dictionary ({@link Map}), where the keys and values are themselves of a given {@link ValueType}.
 */
public record DictType(@Nonnull ValueType keyType, @Nonnull ValueType valueType) implements ValueType {

  public static final ValueType DICT_TYPE = new DictType(ObjectType.OBJECT_TYPE);

  public DictType(@Nonnull ValueType valueType) {
    this(SimpleType.STRING, valueType);
  }

  @Nonnull
  @Override
  public String name() {
    return Messages.format("Dict<{}, {}>", keyType, valueType);
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return Map.class;
  }

  @Nonnull
  @Override
  @SuppressWarnings("PMD.CompareObjectsWithEquals")
  public ValueType rawType(@Nonnull Object value, @Nonnull Iterable<? extends ValueType> candidates) {
    ValueType inferredKkeyType = NullType.INSTANCE;
    ValueType inferredValueType = NullType.INSTANCE;
    if (value instanceof Map<?, ?> map) {
      for (Entry<?, ?> entry : map.entrySet()) {
        inferredKkeyType = ValueAndType.inferType(entry.getKey(), candidates).type();
        inferredValueType = ValueAndType.inferType(entry.getValue(), candidates).type();
        if (inferredKkeyType != NullType.INSTANCE && inferredValueType != NullType.INSTANCE) {
          break;
        }
      }
    }
    return new DictType(inferredKkeyType, inferredValueType);
  }

  @Nullable
  @Override
  @SuppressWarnings("unchecked")
  public <T> T cast(@Nullable Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof Map<?, ?> map) {
      return (T) Loop.map(map, keyType::cast, valueType::cast, EnumFlags.empty());
    }
    throw ValueAndType.typeCastException(value, this).get();
  }

}
