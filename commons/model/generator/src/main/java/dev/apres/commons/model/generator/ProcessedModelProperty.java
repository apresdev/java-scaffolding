package io.lavyzon.commons.model.generator;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;

import io.lavyzon.commons.message.Messages;
import io.lavyzon.commons.message.SimpleMessage;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;
import io.lavyzon.commons.model.annotation.Model.Secret;
import io.lavyzon.commons.model.annotation.Model.Transient;
import io.lavyzon.commons.util.Check;

// wrapper around a processed model property
public class ProcessedModelProperty {

  // the visited method representing the model property
  private final ExecutableElement method;
  // annotation
  private final Property annotation;
  // the name of the Java property
  private final String javaName;
  // the name of the property
  private final String name;

  public ProcessedModelProperty(@Nonnull ExecutableElement method) {
    super();
    this.method = method;
    annotation = method.getAnnotation(Property.class);
    this.javaName = method.getSimpleName().toString();
    if (annotation != null && !annotation.name().isEmpty()) {
      this.name = annotation.name();
    } else {
      this.name = javaName;
    }
  }

  @Nonnull
  public String name() {
    return name;
  }

  @Nonnull
  public ExecutableElement method() {
    return method;
  }

  @Override
  public String toString() {
    return Messages.format("{}#{}", method.getEnclosingElement(), method);
  }

  @Nullable
  /* default */ Property annotation() {
    return annotation;
  }

  @Nonnull
  /* default */ PropertyType type() {
    PropertyType type = annotation == null ? PropertyType.STANDARD : annotation.type();
    Check.that(!type.computed() || method.getModifiers().contains(Modifier.DEFAULT))
        .otherwise(() -> SimpleMessage.of(
            "Computed model properties must be defined with a default method providing the computed value: {}",
            this
        ));
    return type;
  }

  /* default */ boolean secret() {
    return method.getAnnotation(Secret.class) != null;
  }

  @Nullable
  /* default */ Transient modelTransient() {
    return method.getAnnotation(Transient.class);
  }

  /* default */ boolean isTransient() {
    return annotation != null && annotation.type() == PropertyType.LAZY || modelTransient() != null;
  }

  @Nonnull
  /* default */ String javaName() {
    return javaName;
  }

}
