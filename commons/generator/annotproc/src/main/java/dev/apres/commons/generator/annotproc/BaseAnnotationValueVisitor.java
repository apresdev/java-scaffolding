package dev.apres.commons.generator.annotproc;

import javax.lang.model.util.SimpleAnnotationValueVisitor14;

import dev.apres.commons.exception.UnsupportedBranchException;
import dev.apres.commons.message.SimpleMessage;

public abstract class BaseAnnotationValueVisitor<T> extends SimpleAnnotationValueVisitor14<T, Void> {

  @Override
  protected T defaultAction(Object o, Void unused) {
    throw new UnsupportedBranchException(SimpleMessage.of("Unexpected value for annotation member: {}", o));
  }

}
