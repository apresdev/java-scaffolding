package dev.apres.scaffolding.model.generator;

import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;

import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.MethodSpec;

import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.message.Messages;

// internal processor to add @Generated annotation to generated types and methods
/* default */ final class GeneratedProcessor implements DelegateTypeProcessor, DelegatePropertyProcessor {

  /* default */ static final GeneratedProcessor INSTANCE = new GeneratedProcessor();

  private GeneratedProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModel modelType) {
    modelType.builder().addAnnotation(generated(modelType.processed().name().toString()));
  }

  @Override
  public void process(@Nonnull GeneratedModelMethod property) {
    process(property.builder(), property.foundIn(), property.processed().method().getSimpleName());
  }

  /* default */ void process(MethodSpec.Builder builder, Object type, Object method) {
    builder.addAnnotation(generated(Messages.format("{}#{}", type, method)));
  }

  /* default */ AnnotationSpec generated(String from) {
    return JavaPoet.annotation(Generated.class, JavaPoet.arrayInitializer(Stream.of(from, ClassName.get(ModelProcessor.class))));
  }

}
