package dev.apres.scaffolding.model.generator;

import java.lang.annotation.Annotation;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.ExecutableElement;

import com.google.common.collect.ImmutableSet;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model.Equals;
import dev.apres.scaffolding.model.annotation.Model.HashCode;
import dev.apres.scaffolding.model.annotation.Model.Ignore;
import dev.apres.scaffolding.model.annotation.Model.ToString;
import dev.apres.scaffolding.util.Check;

// visitor to find all model property candidates, it creates a GeneratedModelProperty for each property
/* default */ class ModelVisitor extends BaseModelVisitor<GeneratedModelMethod, GeneratedModel> {

  private static final Set<Class<? extends Annotation>> ALL_ANNOTATIONS = ImmutableSet.<Class<? extends Annotation>>builder()
      .addAll(MODEL_ANNOTATIONS)
      .addAll(OBJECT_METHOD_ANNOTATIONS)
      .add(Ignore.class)
      .build();

  // model properties are simply methods (ExecutableElement) in the model interface that take no arguments, and return a non-void type
  // they are also not private or static, and without @ModelIgnore
  // this also looks for implementation of toString, equals or hashCode methods to use, if any
  @Override
  public Optional<GeneratedModelMethod> visitExecutable(ExecutableElement e, GeneratedModel context) {
    if (context.hasProperty(e.getSimpleName().toString())) {
      // the property has already been processed, this means an interface is implemented multiple times
      // interface MyModel extends MyContract1, MyContract3
      // interface MyContract1 extends MyContract2
      // interface MyContract3 extends MyContract2
      // we would discover MyContract2 twice here
      return Optional.empty();
    }
    if (isPublicNoArg(e)) {
      if (isIgnored(e)) {
        return Optional.empty();
      }
      // public no-arg method with a return type
      // if it has one of the model annotations (Property, Secret, Transient)
      // or if it is not marked as toString, equals or hashCode
      // then process it as a model property
      if (isModelProperty(e)) {
        return Optional.of(new GeneratedModelMethod(context, e.getEnclosingElement(), e));
      }
    }

    // check if it can be processed as toString, equals or hashCode, if so this method is handled and we can return
    if (isPublicInstanceMethod(e) && processObjectMethods(e, context)) {
      return Optional.empty();
    }

    // at this point, we not sure what this is, make sure it is not annotated with anything we handled, as that wouldn't make any sense
    for (Class<? extends Annotation> annotation : ALL_ANNOTATIONS) {
      Check.that(e.getAnnotation(annotation) == null)
          .otherwise(() -> SimpleMessage.of(
              """
              Annotation {} only makes sense on public, non-static, no-arg method returning a non-void value. \
              It makes no sense on {}#{}.
              """,
              annotation.getSimpleName(),
              context.processed().type(),
              e.getSimpleName()
          ));
    }
    return Optional.empty();
  }

  private boolean processObjectMethods(ExecutableElement method, GeneratedModel context) {
    if (method.getAnnotation(ToString.class) != null) {
      context.objectMethodProcessor().processToString(method, context);
      return true;
    }
    if (method.getAnnotation(Equals.class) != null) {
      context.objectMethodProcessor().processEquals(method, context);
      return true;
    }
    if (method.getAnnotation(HashCode.class) != null) {
      context.objectMethodProcessor().processHashCode(method, context);
      return true;
    }
    return false;
  }

}
