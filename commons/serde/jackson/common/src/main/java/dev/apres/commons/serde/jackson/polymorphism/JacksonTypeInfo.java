package dev.apres.scaffolding.serde.jackson.polymorphism;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.Id;
import com.fasterxml.jackson.databind.annotation.JsonTypeIdResolver;

/**
 * Custom {@link com.fasterxml.jackson.annotation.JsonTypeInfo} annotation using the {@link PolymorphicTypeIdentifierResolver} and {@code @type} for
 * the type identifier property.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonTypeInfo(use = Id.CUSTOM, property = "@type")
@JsonTypeIdResolver(PolymorphicTypeIdentifierResolver.class)
public @interface JacksonTypeInfo {

  @Nonnull
  Class<?> defaultImplementation() default JsonTypeInfo.class;

}
