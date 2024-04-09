package dev.apres.scaffolding.generator.annotproc;

import java.util.List;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.AnnotationValueVisitor;
import javax.lang.model.type.TypeMirror;

import dev.apres.scaffolding.util.Loop;

public final class AnnotationClassArrayValue extends BaseAnnotationValueVisitor<List<TypeMirror>> {

  public static final AnnotationValueVisitor<List<TypeMirror>, Void> INSTANCE = new AnnotationClassArrayValue();

  private AnnotationClassArrayValue() {
    super();
  }

  @Override
  public List<TypeMirror> visitArray(List<? extends AnnotationValue> vals, Void unused) {
    return Loop.map(vals, AnnotationClassValue.INSTANCE::visit);
  }

}
