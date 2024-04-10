package dev.apres.scaffolding.generator.annotproc;

import javax.lang.model.element.AnnotationValueVisitor;
import javax.lang.model.type.TypeMirror;

public final class AnnotationClassValue extends BaseAnnotationValueVisitor<TypeMirror> {

  public static final AnnotationValueVisitor<TypeMirror, Void> INSTANCE = new AnnotationClassValue();

  private AnnotationClassValue() {
    super();
  }

  @Override
  public TypeMirror visitType(TypeMirror t, Void unused) {
    return t;
  }

}
