package io.lavyzon.commons.serde.jackson.yaml;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.google.common.collect.ImmutableMap;

import io.lavyzon.commons.serde.jackson.JacksonHelper;
import io.lavyzon.commons.serde.jackson.polymorphism.JacksonTypeInfo;
import io.lavyzon.commons.type.TypeWrapper;

public class TypeIdentifierPreservingDeserializer extends JsonDeserializer<Object> {

  private static final String TYPE_IDENTIFIER_PROPERTY;

  static {
    JsonTypeInfo jsonTypeInfo = JacksonTypeInfo.class.getAnnotation(JsonTypeInfo.class);
    TYPE_IDENTIFIER_PROPERTY = jsonTypeInfo.property();
  }

  @SuppressWarnings("unchecked")
  @Override
  public Object deserialize(JsonParser parser, DeserializationContext context) throws IOException {
    if (parser.isExpectedStartObjectToken()) {
      ImmutableMap.Builder<String, Object> map = ImmutableMap.builder();
      Object typeIdentifier = parser.getTypeId();
      if (typeIdentifier != null) {
        map.put(TYPE_IDENTIFIER_PROPERTY, String.valueOf(typeIdentifier));
      }
      JavaType type = JacksonHelper.convert(context.getTypeFactory(), TypeWrapper.of(Map.class, String.class, TypeIdentifierPreservingValue.class));
      map.putAll((Map<String, ?>) context.readValue(parser, type));
      return map.build();
    }
    if (parser.isExpectedStartArrayToken()) {
      JavaType type = JacksonHelper.convert(context.getTypeFactory(), TypeWrapper.of(List.class, TypeIdentifierPreservingValue.class));
      return context.readValue(parser, type);
    }
    return context.readValue(parser, Object.class);
  }

}
