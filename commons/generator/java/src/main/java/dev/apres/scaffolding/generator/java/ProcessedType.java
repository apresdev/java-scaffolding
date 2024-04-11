package dev.apres.scaffolding.generator.java;

import java.lang.annotation.Annotation;
import javax.annotation.Nonnull;
import javax.lang.model.element.TypeElement;

import com.squareup.javapoet.ClassName;

// a wrapper around a type annotated with the given annotation
public record ProcessedType<A extends Annotation>(@Nonnull TypeElement type, @Nonnull ClassName name, @Nonnull A annotation) {

  public ProcessedType(@Nonnull TypeElement type, @Nonnull Class<? extends A> annotationType) {
    this(type, ClassName.get(type), type.getAnnotation(annotationType));
  }

  @Override
  public String toString() {
    return type.toString();
  }

}
