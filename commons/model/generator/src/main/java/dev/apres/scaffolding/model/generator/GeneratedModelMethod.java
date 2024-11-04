package dev.apres.scaffolding.model.generator;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;

import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.MethodSpec.Builder;
import com.squareup.javapoet.TypeName;
import org.immutables.value.Value;

import dev.apres.scaffolding.generator.annotproc.ParameterizedTypes;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model.Equals;
import dev.apres.scaffolding.model.annotation.Model.HashCode;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;
import dev.apres.scaffolding.model.annotation.Model.ToString;
import dev.apres.scaffolding.util.Check;

// wrapper around a generated model property
/* default */ class GeneratedModelMethod {

  private static final int MAP_ARGS = 2;

  // reference to the model class being generated this property belongs to
  private final GeneratedModel parent;
  // the type where the property was found
  private final Element foundIn;
  // reference to the model property being  processed
  private final ProcessedModelProperty processed;
  // the builder for the generated method
  private final Builder builder;
  // the processors to apply
  private final List<DelegatePropertyProcessor> processors;

  // the resolved type of the property
  private ParameterizedTypes parameterizedTypes;

  /* default */ GeneratedModelMethod(@Nonnull GeneratedModel parent, @Nonnull Element foundIn, @Nonnull ExecutableElement method) {
    super();
    this.processed = new ProcessedModelProperty(method);
    Check.that(method.getAnnotation(ToString.class) == null
               && method.getAnnotation(Equals.class) == null
               && method.getAnnotation(HashCode.class) == null)
        .otherwise(() -> SimpleMessage.of(
            "Model properties cannot be annotated with @Model.ToString, @Model.Equals or @Model.HashCode: {}",
            processed
        ));
    assertAny(parent.context(), processed);

    this.parent = parent;
    this.foundIn = foundIn;
    this.builder = MethodSpec.methodBuilder(method.getSimpleName().toString())
        .addModifiers(Modifier.PUBLIC)
        .addAnnotation(Override.class);
    this.processors = List.of(
        GeneratedProcessor.INSTANCE,
        NullProcessor.INSTANCE,
        ImmutableProcessor.INSTANCE,
        JacksonProcessor.INSTANCE,
        SingularDeserializerProcessor.INSTANCE,
        UnitProcessor.INSTANCE,
        DeprecatedProcessor.INSTANCE
    );
  }

  /* default */ void process(Map<String, TypeMirror> variableTypes) {
    this.parameterizedTypes = new ParameterizedTypes(parent.context(), variableTypes);
    builder.returns(parameterizedTypes.resolve(TypeName.get(processed.method().getReturnType())));

    if (!check()) {
      if (processed.method().getModifiers().contains(Modifier.DEFAULT)) {
        builder.addStatement(
            "return $T.super.$L()",
            parent.context().types().erasure(parent.processed().type().asType()),
            processed.method().getSimpleName().toString()
        );
      } else {
        builder.addModifiers(Modifier.ABSTRACT);
      }
    }
    for (DelegatePropertyProcessor processor : processors) {
      processor.process(this);
    }
  }

  @Nonnull
  /* default */ MethodSpec build() {
    return builder.build();
  }

  @Nonnull
  /* default */ ProcessedModelProperty processed() {
    return processed;
  }

  @Nonnull
  /* default */ GeneratedModel parent() {
    return parent;
  }

  @Nonnull
  /* default */ Element foundIn() {
    return foundIn;
  }

  @Nonnull
  /* default */ Builder builder() {
    return builder;
  }

  /* default */ boolean any() {
    return isAny(processed.annotation());
  }

  /* default */ boolean check() {
    return processed.method().getAnnotation(Value.Check.class) != null;
  }

  @Nonnull
  /* default */ ParameterizedTypes parameterizedTypes() {
    return parameterizedTypes;
  }

  @Nonnull
  /* default */ TypeMirror type() {
    return parameterizedTypes.resolve(processed.method().getReturnType());
  }

  // checks that properties marked as 'any' are indeed hash maps with string keys
  private static void assertAny(ProcessorContext context, ProcessedModelProperty processed) {
    Check.that(!isAny(processed.annotation()) || isMapWithStringKeysAndObjectValues(context, processed))
        .otherwise(() -> SimpleMessage.of(
            "The any flag on @Property only makes sense on map properties with String keys and Object values, not: {} returning {}",
            processed,
            processed.method().getReturnType()
        ));
  }

  private static boolean isMapWithStringKeysAndObjectValues(ProcessorContext context, ProcessedModelProperty processed) {
    TypeMirror type = processed.method().getReturnType();
    if (context.isMap(type) && type instanceof DeclaredType declaredType) {
      List<? extends TypeMirror> args = declaredType.getTypeArguments();
      if (args.size() == MAP_ARGS) {
        return context.types().isSameType(args.get(0), context.getType(String.class))
               // if the property is transient, then it is not deserialized and the type of the values doesn't matter since they will only be read
               && (context.types().isSameType(args.get(1), context.getType(Object.class)) || processed.isTransient());
      }
    }
    return false;
  }

  private static boolean isAny(Property annotation) {
    return annotation != null && annotation.usage() == PropertyUsage.ANY;
  }

}
