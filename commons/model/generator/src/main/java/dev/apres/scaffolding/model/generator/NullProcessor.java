package dev.apres.scaffolding.model.generator;

import java.lang.annotation.Annotation;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.lang.model.element.ExecutableElement;

import dev.apres.scaffolding.message.SimpleMessage;

// processor to add Nonnull or Nullable annotations on every model property
/* default */ final class NullProcessor implements DelegatePropertyProcessor {

  /* default */ static final NullProcessor INSTANCE = new NullProcessor();

  private NullProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModelMethod property) {
    ExecutableElement method = property.processed().method();
    Optional<Class<? extends Annotation>> annotation = Optional.empty();
    if (method.getAnnotation(Nullable.class) != null) {
      annotation = Optional.of(Nullable.class);
    } else if (!method.getReturnType().getKind().isPrimitive()) {
      annotation = Optional.of(Nonnull.class);
      if (method.getAnnotation(Nonnull.class) == null && !property.check()) {
        property.parent().context().warn(SimpleMessage.of(
            "{} doesn't define @Nonnull or @Nullable, it is recommended to explicitly declare it for all model properties. Assuming @Nonnull.",
            property.processed()
        ));
      }
    }
    annotation.ifPresent(a -> property.builder().addAnnotation(a));
  }

}
