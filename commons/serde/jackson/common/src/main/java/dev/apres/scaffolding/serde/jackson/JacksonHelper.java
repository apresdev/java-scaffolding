package dev.apres.scaffolding.serde.jackson;

import java.util.List;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;

import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.type.TypeWrapper;
import dev.apres.scaffolding.util.Loop;

public class JacksonHelper {

  private static final JavaType[] EMPTY_JAVA_TYPE_ARRAY = new JavaType[0];

  @Nonnull
  protected final JavaType convert(@Nonnull final ObjectMapper mapper, @Nonnull final TypeWrapper type) {
    return convert(mapper.getTypeFactory(), type);
  }

  @Nonnull
  protected final ObjectMapper configure(@Nonnull final ObjectMapper mapper, @Nonnull final SerializationContext context) {
    if (context.includeNulls()) {
      return mapper.copy().setSerializationInclusion(Include.ALWAYS);
    } else if (context.includeEmpty()) {
      return mapper.copy().setSerializationInclusion(Include.NON_NULL);
    }
    return mapper;
  }

  @Nonnull
  public static JavaType convert(@Nonnull final TypeFactory typeFactory, @Nonnull final TypeWrapper type) {
    final Class<?> baseType = type.baseType();
    if (type.parameterTypes().isEmpty()) {
      return typeFactory.constructType(baseType);
    }
    final List<JavaType> parameters = Loop.map(type.parameterTypes(), parameter -> convert(typeFactory, parameter));
    return typeFactory.constructParametricType(baseType, parameters.toArray(EMPTY_JAVA_TYPE_ARRAY));
  }

}
