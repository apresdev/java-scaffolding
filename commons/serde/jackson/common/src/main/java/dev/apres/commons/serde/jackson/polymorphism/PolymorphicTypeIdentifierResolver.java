package dev.apres.scaffolding.serde.jackson.polymorphism;

import java.io.IOException;
import java.util.Optional;
import java.util.function.BiFunction;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.Id;
import com.fasterxml.jackson.databind.DatabindContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.jsontype.impl.TypeIdResolverBase;

import dev.apres.scaffolding.serde.polymorphism.PolymorphicResolver;
import dev.apres.scaffolding.util.Classes;

/**
 * {@link com.fasterxml.jackson.databind.jsontype.TypeIdResolver} used to resolve implementation types and type identifiers for polymorphic (de)
 * serialization using a {@link dev.apres.scaffolding.serde.polymorphism.PolymorphicResolver}.
 *
 * <p>Unfortunately this needs to be instantiated by Jackson based on the value provided with
 * {@link com.fasterxml.jackson.databind.annotation.JsonTypeIdResolver}. This means that the
 * {@link dev.apres.scaffolding.serde.polymorphism.PolymorphicResolver} cannot be injected by dependency injection, instead we rely on a static
 * singleton
 */

public class PolymorphicTypeIdentifierResolver extends TypeIdResolverBase {

  private final PolymorphicResolver resolver;
  private JavaType baseType;

  public PolymorphicTypeIdentifierResolver() {
    super();
    this.resolver = PolymorphicTypeResolverModule.POLYMORPHIC_RESOLVER.get();
  }

  @Override
  public void init(JavaType baseType) {
    super.init(baseType);
    this.baseType = baseType;
  }

  @Override
  public JavaType typeFromId(DatabindContext context, String id) throws IOException {
    Optional<Class<?>> type = resolver.implementation(baseType.getRawClass(), id);
    if (type.isEmpty()) {
      // if the resolver doesn't know the type identifier check if maybe the id is a class name
      type = Classes.loadIfPresent(id);
    }
    return type.map(t -> context.constructSpecializedType(baseType, t))
        .orElseGet(() -> getDefaultType(baseType, context::constructSpecializedType));
  }

  @Override
  public String idFromValue(Object value) {
    return idFromValueAndType(value, value.getClass());
  }

  @Override
  public String idFromValueAndType(Object value, Class<?> suggestedType) {
    // find the type identifier using the resolver, otherwise use the class name
    return resolver.typeIdentifier(suggestedType)
        .orElseGet(suggestedType::getName);
  }

  @Override
  public Id getMechanism() {
    return Id.CUSTOM;
  }

  /* default */ JavaType getDefaultType(JavaType baseType, BiFunction<JavaType, Class<?>, JavaType> typeBuilder) {
    JacksonTypeInfo typeInfo = baseType.getRawClass().getAnnotation(JacksonTypeInfo.class);
    Class<?> defaultImpl = typeInfo == null ? null : typeInfo.defaultImplementation();
    if (defaultImpl == null || JsonTypeInfo.class.equals(defaultImpl)) {
      return baseType;
    }
    return typeBuilder.apply(baseType, defaultImpl);
  }

}
