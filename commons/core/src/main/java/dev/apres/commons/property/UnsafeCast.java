package dev.apres.scaffolding.property;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.SimpleMessage;

// just a place to put all the somewhat unsafe cast we do
/* default */ final class UnsafeCast {

  private UnsafeCast() {
    throw new AssertionError();
  }

  /* default */ static <T> T cast(Object value) {
    @SuppressWarnings("unchecked") T castValue = (T) value;
    return castValue;
  }

  /* default */ static <T> T cast(Object value, Class<T> type) {
    if (value != null && type.isAssignableFrom(value.getClass())) {
      @SuppressWarnings("unchecked") T castValue = (T) value;
      return castValue;
    }
    throw new ClassCastException(SimpleMessage.of("Can't cast {} to {}", value, type).message());
  }

  /* default */ static <T> T castToTypeOf(@Nullable Object value, @Nonnull T targetObjectType) {
    Class<?> type = targetObjectType.getClass();
    if (Map.class.isAssignableFrom(type)) {
      type = Map.class;
    } else if (Iterable.class.isAssignableFrom(type)) {
      type = Iterable.class;
    }
    @SuppressWarnings("unchecked") Class<T> castType = (Class<T>) type;
    return cast(value, castType);
  }

}
