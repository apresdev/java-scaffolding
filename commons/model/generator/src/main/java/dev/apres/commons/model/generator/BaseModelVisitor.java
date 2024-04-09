package dev.apres.scaffolding.model.generator;

import java.lang.annotation.Annotation;
import java.util.Set;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.type.TypeKind;

import dev.apres.scaffolding.generator.annotproc.BaseElementVisitor;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model.Equals;
import dev.apres.scaffolding.model.annotation.Model.HashCode;
import dev.apres.scaffolding.model.annotation.Model.Ignore;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.Secret;
import dev.apres.scaffolding.model.annotation.Model.ToString;
import dev.apres.scaffolding.model.annotation.Model.Transient;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.util.Check;

public class BaseModelVisitor<R, C> extends BaseElementVisitor<R, C> {

  private static final String PROPERTY_BASED_OBJECT = PropertyBasedObject.class.getName();

  protected static final Set<Class<? extends Annotation>> MODEL_ANNOTATIONS = Set.of(
      Property.class,
      Secret.class,
      Transient.class
  );
  protected static final Set<Class<? extends Annotation>> OBJECT_METHOD_ANNOTATIONS = Set.of(
      ToString.class,
      Equals.class,
      HashCode.class
  );

  public BaseModelVisitor() {
    super(true);
  }

  protected boolean isNoArgWithReturnType(ExecutableElement method) {
    return method.getParameters().isEmpty() && method.getReturnType().getKind() != TypeKind.VOID;
  }

  protected boolean isPublicInstanceMethod(ExecutableElement method) {
    return method.getModifiers().contains(Modifier.PUBLIC) && !method.getModifiers().contains(Modifier.STATIC);
  }

  protected boolean isPublicNoArg(ExecutableElement method) {
    return isPublicInstanceMethod(method) && isNoArgWithReturnType(method);
  }

  protected boolean isIgnored(ExecutableElement method) {
    Ignore ignore = method.getAnnotation(Ignore.class);
    // ignored methods should have a default implementation, given that non will be implemented by Immutables
    Check.that(ignore == null || method.getModifiers().contains(Modifier.DEFAULT))
        .otherwise(() -> SimpleMessage.of("Methods annotated with @ModelIgnore should have a default implementation: {}#{}",
                                          method.getEnclosingElement(), method
        ));
    // ignore any method defined by PropertyBasedObject, those will be taken care of separately
    return ignore != null || PROPERTY_BASED_OBJECT.equals(method.getEnclosingElement().toString());
  }

  protected boolean hasModelPropertyAnnotation(ExecutableElement method) {
    return hasAnnotation(method, MODEL_ANNOTATIONS);
  }

  // if it has one of the model annotations (Property, Secret, Transient)
  // or if it is not marked as toString, equals or hashCode
  protected boolean isObjectAnnotation(ExecutableElement method) {
    return hasAnnotation(method, OBJECT_METHOD_ANNOTATIONS);
  }

  protected boolean isModelProperty(ExecutableElement method) {
    return hasModelPropertyAnnotation(method) || !isObjectAnnotation(method);
  }

  protected boolean hasAnnotation(ExecutableElement method, Iterable<Class<? extends Annotation>> annotations) {
    for (Class<? extends Annotation> annotation : annotations) {
      if (method.getAnnotation(annotation) != null) {
        return true;
      }
    }
    return false;
  }

}
