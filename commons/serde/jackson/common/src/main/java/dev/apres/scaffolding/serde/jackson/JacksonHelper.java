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
  protected final JavaType convert(@Nonnull ObjectMapper mapper, @Nonnull TypeWrapper type) {
    return convert(mapper.getTypeFactory(), type);
  }

  @Nonnull
  protected final ObjectMapper configure(@Nonnull ObjectMapper mapper, @Nonnull SerializationContext context) {
    if (context.includeNulls()) {
      return mapper.copy().setSerializationInclusion(Include.ALWAYS);
    }
    return mapper;
  }

  @Nonnull
  public static JavaType convert(@Nonnull TypeFactory typeFactory, @Nonnull TypeWrapper type) {
    Class<?> baseType = type.baseType();
    if (type.parameterTypes().isEmpty()) {
      return typeFactory.constructType(baseType);
    }
    List<JavaType> parameters = Loop.map(type.parameterTypes(), parameter -> convert(typeFactory, parameter));
    return typeFactory.constructParametricType(baseType, parameters.toArray(EMPTY_JAVA_TYPE_ARRAY));
  }

}
