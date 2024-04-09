package dev.apres.scaffolding.model.generator;

import java.util.Collection;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

import com.google.common.collect.Sets;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.TypeSpec.Builder;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;

// processor to generate a Dagger module with the polymorphic bindings needed to deserialize the model object from its base class
/* default */ final class PolymorphicProcessor implements DelegateTypeProcessor {

  // Jackson and Dagger are not in the classpath of the annotation processor, we need to refer to those annotations by their fully qualified names
  private static final String JACKSON_TYPE_INFO = "dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo";
  private static final ClassName POLYMORPHIC_BINDING = ClassName.bestGuess("dev.apres.scaffolding.serde.polymorphism.PolymorphicBinding");
  private static final ClassName DAGGER_MODULE = ClassName.bestGuess("dagger.Module");
  private static final ClassName DAGGER_PROVIDES = ClassName.bestGuess("dagger.Provides");
  private static final ClassName DAGGER_INTO_SET = ClassName.bestGuess("dagger.multibindings.IntoSet");
  private static final String NAME_FORMAT = "_{}_Module";

  /* default */ static final PolymorphicProcessor INSTANCE = new PolymorphicProcessor();

  private PolymorphicProcessor() {
    super();
  }

  @SuppressWarnings("PMD.GuardLogStatement")
  @Override
  public void process(@Nonnull GeneratedModel modelType) {
    ProcessorContext context = modelType.context();
    ProcessedType<Model> processed = modelType.processed();
    String typeIdentifier = processed.annotation().typeIdentifier();
    // only process models defining a type identifier
    if (!typeIdentifier.isBlank()) {
      Collection<TypeMirror> polymorphicTypes = polymorphicTypes(context, processed);

      if (polymorphicTypes.isEmpty()) {
        context.warn(SimpleMessage.of("Polymorphic type identifier specified for {}, but it doesn't implement any class annotated with {}",
                                      processed, JACKSON_TYPE_INFO
        ));
        return;
      }

      ClassName name = JavaPoet.generatedClassFrom(processed.name(), NAME_FORMAT);
      Builder builder = TypeSpec.interfaceBuilder(name)
          .addModifiers(Modifier.PUBLIC)
          .addAnnotation(GeneratedProcessor.INSTANCE.generated(processed.name().toString()))
          .addAnnotation(DAGGER_MODULE);

      for (TypeMirror polymorphicType : polymorphicTypes) {
        builder.addMethod(MethodSpec.methodBuilder(Messages.format(
                "provide{}{}PolymorphicBinding",
                processed.type().getSimpleName(),
                context.types().asElement(polymorphicType).getSimpleName()
            ))
                              .addAnnotation(DAGGER_PROVIDES)
                              .addAnnotation(DAGGER_INTO_SET)
                              .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                              .returns(POLYMORPHIC_BINDING)
                              .addStatement("return $T.of($S, $T.class, $T.class)", POLYMORPHIC_BINDING, typeIdentifier, polymorphicType,
                                            processed.type()
                              )
                              .build());
      }

      JavaPoet.writeGenerated(context.filer(), context::info, context::error, builder, name, processed);
    }
  }

  // finds the polymorphic types that this model implements, that is any interface with the @JacksonTypeInfo annotation
  private Collection<TypeMirror> polymorphicTypes(ProcessorContext context, ProcessedType<Model> processed) {
    return polymorphicTypes(context.types(), context.getType(JACKSON_TYPE_INFO), processed.type());
  }

  private Collection<TypeMirror> polymorphicTypes(Types types, TypeMirror jacksonTypeInfo, TypeElement type) {
    // use a set as the same interface could be implemented multiple times depending on the complexity of the class hierarchy
    Set<TypeMirror> polymorphicTypes = Sets.newLinkedHashSet();
    for (TypeMirror implemented : type.getInterfaces()) {
      for (AnnotationMirror annotationMirror : types.asElement(implemented).getAnnotationMirrors()) {
        if (types.isSameType(jacksonTypeInfo, annotationMirror.getAnnotationType())) {
          polymorphicTypes.add(implemented);
        }
      }
      // recursively look for implemented interfaces with @JacksonTypeInfo
      polymorphicTypes.addAll(polymorphicTypes(types, jacksonTypeInfo, (TypeElement) types.asElement(implemented)));
    }
    return polymorphicTypes;
  }

}
