package dev.apres.scaffolding.type;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Loop;

/**
 * A wrapper around a value and its {@link ValueType} discovered at runtime.
 *
 * @param value the value
 * @param type the type
 * @param parsed the string the value was parsed from, if parsed
 */
public record ValueAndType(@Nullable Object value, @Nonnull ValueType type, @Nullable String parsed) {

  private static final Iterable<ValueType> DEFAULT_TYPES = ImmutableList.<ValueType>builder()
      .add(EnumType.ENUM_TYPE)
      .add(ArrayType.ARRAY_TYPE)
      .add(DictType.DICT_TYPE)
      .add(SimpleType.values())
      .add(ObjectType.OBJECT_TYPE)
      .build();
  private static final Iterable<ValueType> DEFAULT_TYPES_FOR = ImmutableList.<ValueType>builder()
      .add(EnumType.ENUM_TYPE)
      .add(ArrayType.ARRAY_TYPE)
      .add(DictType.DICT_TYPE)
      .add(NumberType.values())
      .add(DateType.values())
      .add(SimpleType.values())
      .add(ObjectType.OBJECT_TYPE)
      .build();
  private static final Map<Class<?>, Class<?>> BOXED_TYPES = Map.of(
      short.class, Short.class,
      int.class, Integer.class,
      long.class, Long.class,
      float.class, Float.class,
      double.class, Double.class,
      boolean.class, Boolean.class
  );
  private static final char QUOTE = '"';

  public ValueAndType(@Nullable Object value, @Nonnull ValueType type) {
    this(value, type, null);
  }

  /**
   * Infers the type of a value using the default type candidates.
   *
   * <ul>
   *   <li>{@link EnumType}</li>
   *   <li>{@link ArrayType}</li>
   *   <li>{@link DictType}</li>
   *   <li>{@link SimpleType#BOOLEAN}</li>
   *   <li>{@link SimpleType#NUMBER}</li>
   *   <li>{@link SimpleType#DATE_TIME}</li>
   *   <li>{@link SimpleType#STRING}</li>
   *   <li>{@link SimpleType#BINARY}</li>
   *   <li>{@link ObjectType}</li>
   * </ul>
   */
  @Nonnull
  public static ValueAndType inferType(@Nullable Object value) {
    return inferType(value, DEFAULT_TYPES);
  }

  /**
   * Infers the type of a value using the provided type candidates.
   */
  @Nonnull
  public static ValueAndType inferType(@Nullable Object value, ValueType... candidates) {
    return inferType(value, List.of(candidates));
  }

  /**
   * Infers the type of a value using the provided type candidates.
   */
  @Nonnull
  public static ValueAndType inferType(@Nullable Object value, @Nonnull Iterable<? extends ValueType> candidates) {
    if (Null.isNull(value)) {
      return new ValueAndType(value, NullType.INSTANCE);
    }
    if (value instanceof ValueAndType valueAndType) {
      return valueAndType;
    }
    if (value instanceof Optional<?> optional) {
      return inferType(optional.orElse(null), candidates);
    }
    if (value instanceof String string) {
      return inferStringType(string, candidates);
    }
    return inferNonStringType(value, candidates);
  }

  @Nonnull
  public static ValueType typeFor(@Nonnull Class<?> type) {
    return typeFor(type, DEFAULT_TYPES_FOR);
  }

  @Nonnull
  public static ValueType typeFor(@Nonnull Class<?> type, @Nonnull Iterable<? extends ValueType> candidates) {
    Class<?> typeToLookup = type;
    if (typeToLookup.isPrimitive()) {
      typeToLookup = BOXED_TYPES.get(typeToLookup);
    }
    for (ValueType candidate : candidates) {
      if (candidate.javaType().isAssignableFrom(typeToLookup)) {
        return candidate.rawType(typeToLookup, candidates);
      }
    }
    return new ObjectType(typeToLookup);
  }

  @Nonnull
  public static ValueType parameterizedTypeFor(@Nonnull Class<?> parameterizedType, @Nonnull List<ValueType> arguments) {
    return parameterizedTypeFor(parameterizedType, arguments, DEFAULT_TYPES_FOR);
  }

  @Nonnull
  public static ValueType parameterizedTypeFor(
      @Nonnull Class<?> parameterizedType,
      @Nonnull List<ValueType> arguments,
      @Nonnull Iterable<? extends ValueType> candidates
  ) {
    ValueType rawType = typeFor(parameterizedType, DEFAULT_TYPES_FOR);
    if (rawType instanceof ParameterizedValueType parameterizedValueType) {
      return parameterizedValueType.forArguments(arguments);
    }
    if (rawType instanceof ObjectType objectType) {
      return new ParameterizedObjectType(objectType.type(), arguments);
    }
    return rawType;
  }

  /* default */
  static Supplier<TypeException> typeCastException(@Nonnull Object value, @Nonnull ValueType type) {
    return () -> new TypeException(SimpleMessage.of("Can't cast object of type {} ({}) to {}", value.getClass(), value, type.name()));
  }

  @SuppressWarnings("PMD.CompareObjectsWithEquals")
  private static ValueAndType inferNonStringType(Object value, Iterable<? extends ValueType> candidates) {
    Class<?> type = value.getClass();
    boolean objectCandidate = false;
    for (ValueType candidate : candidates) {
      if (candidate == ObjectType.OBJECT_TYPE) {
        objectCandidate = true;
        continue;
      }
      if (candidate.isAssignableFrom(type)) {
        return new ValueAndType(value, candidate.rawType(value, candidates));
      }
    }
    if (type.isArray()) {
      return inferType(ArrayType.arrayToList(value), candidates);
    }
    if (objectCandidate) {
      return new ValueAndType(value, ObjectType.OBJECT_TYPE.rawType(value, candidates));
    }
    throw new TypeException(SimpleMessage.of("Unable to infer type of {} as one of {}", value, candidates));
  }

  private static ValueAndType inferStringType(String value, Iterable<? extends ValueType> candidates) {
    if (value.isEmpty()) {
      return new ValueAndType(value, SimpleType.STRING, value);
    }
    String toParse = value;
    int lastChar = value.length() - 1;
    if (value.charAt(0) == QUOTE && value.charAt(lastChar) == QUOTE) {
      toParse = value.substring(1, lastChar);
    }
    for (ValueType candidate : candidates) {
      Optional<?> parsed = candidate.parse(toParse);
      if (parsed.isPresent()) {
        return new ValueAndType(parsed.get(), candidate.rawType(parsed.get(), candidates), value);
      }
    }
    throw new TypeException(SimpleMessage.of(
        "Can't parse string '{}' into one of the following types: {}",
        value,
        Loop.map(candidates, ValueType::name)
    ));
  }

}
