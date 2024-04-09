package dev.apres.scaffolding.serde.jackson.helper;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.google.common.base.Splitter;

import dev.apres.scaffolding.serde.jackson.JacksonHelper;
import dev.apres.scaffolding.type.TypeWrapper;

public final class SingletonOrCollectionDeserializer {

  private static final Splitter COMMA_SPLITTER = Splitter.on(',').trimResults();

  private SingletonOrCollectionDeserializer() {
    throw new AssertionError();
  }

  public static <T, C extends Collection<T>> C deserialize(
      @Nonnull JsonParser parser,
      @Nonnull DeserializationContext context,
      @Nonnull Class<C> collectionType,
      @Nonnull TypeWrapper elementType,
      @Nonnull Function<T, ? extends C> singletonList,
      boolean commaSeparated
  ) throws IOException {
    if (parser.isExpectedStartArrayToken()) {
      JavaType type = JacksonHelper.convert(context.getTypeFactory(), TypeWrapper.builder(collectionType).addParameter(elementType).build());
      @SuppressWarnings("unchecked") C collection = (C) context.findRootValueDeserializer(type).deserialize(parser, context);
      return collection;
    }
    JavaType type = JacksonHelper.convert(context.getTypeFactory(), elementType);
    @SuppressWarnings("unchecked") T singleton = (T) context.findRootValueDeserializer(type).deserialize(parser, context);
    if (commaSeparated && singleton instanceof String commaSeparatedValues) {
      return split(collectionType, commaSeparatedValues);
    }
    return singletonList.apply(singleton);
  }

  @SuppressWarnings("unchecked")
  private static <T, C extends Collection<T>> C split(Class<C> collectionType, CharSequence commaSeparatedValues) {
    List<String> list = COMMA_SPLITTER.splitToList(commaSeparatedValues);
    if (Set.class.isAssignableFrom(collectionType)) {
      return (C) Set.copyOf(list);
    }
    return (C) list;
  }

}
