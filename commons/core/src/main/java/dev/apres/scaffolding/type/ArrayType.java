package dev.apres.scaffolding.type;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Loop;
import dev.apres.scaffolding.util.Loop.IterableOption;

/**
 * {@link ValueType} to represent an array of values, where elements are themselves of a given {@link ValueType}.
 */
public record ArrayType(@Nonnull ValueType elementType) implements ParameterizedValueType {

  private static final char OPEN_ARRAY = '[';
  private static final char CLOSE_ARRAY = ']';
  private static final Splitter ARRAY_SPLITTER = Splitter.on(',').trimResults();

  public static final ValueType ARRAY_TYPE = new ArrayType(ObjectType.OBJECT_TYPE);

  @Nonnull
  @Override
  public String name() {
    return Messages.format("{}[]", elementType());
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return Iterable.class;
  }

  @Nonnull
  @Override
  @SuppressWarnings("PMD.CompareObjectsWithEquals")
  public ValueType rawType(@Nonnull Object value, @Nonnull Iterable<? extends ValueType> candidates) {
    if (value instanceof Class) {
      return ARRAY_TYPE;
    }
    ValueType type = NullType.INSTANCE;
    if (value instanceof Iterable<?> iterable) {
      for (Object element : iterable) {
        type = ValueAndType.inferType(element, candidates).type();
        if (type != NullType.INSTANCE) {
          break;
        }
      }
    }
    return new ArrayType(type);
  }

  @Nullable
  @Override
  @SuppressWarnings("unchecked")
  public <T> T cast(@Nullable Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof String string) {
      Optional<T> parsed = parse(string);
      if (parsed.isPresent()) {
        return parsed.get();
      }
    }
    if (value instanceof Iterable<?> iterable) {
      return Loop.map(iterable, elementType::cast, EnumFlags.of(IterableOption.ALLOW_NULL_VALUES));
    }
    return (T) convert(value).orElseThrow(ValueAndType.typeCastException(value, this));
  }

  @Nonnull
  @Override
  @SuppressWarnings("unchecked")
  public <T> Optional<T> parse(@Nonnull String value) {
    int lastChar = value.length() - 1;
    if (value.charAt(0) == OPEN_ARRAY && value.charAt(lastChar) == CLOSE_ARRAY) {
      return Optional.of((T) ARRAY_SPLITTER.splitToList(value.substring(1, lastChar)));
    }
    return Optional.empty();
  }

  @Nonnull
  @Override
  public <T> Optional<T> convert(@Nonnull Object value) {
    if (value.getClass().isArray()) {
      return Optional.ofNullable(cast(arrayToList(value)));
    }
    return Optional.empty();
  }

  @Nonnull
  @Override
  public List<ValueType> arguments() {
    return List.of(elementType);
  }

  @Nonnull
  @Override
  public ParameterizedValueType forArguments(@Nonnull List<ValueType> arguments) {
    Check.that(arguments.size() == 1)
        .otherwise(() -> SimpleMessage.of("An array type should define exactly one type argument"));
    return new ArrayType(arguments.get(0));
  }

  /* default */
  static Iterable<Object> arrayToList(Object array) {
    int length = Array.getLength(array);
    ImmutableList.Builder<Object> list = ImmutableList.builderWithExpectedSize(length);
    for (int i = 0; i < length; i++) {
      list.add(Array.get(array, i));
    }
    return list.build();
  }

}
