package dev.apres.scaffolding.model.generator;

import javax.annotation.Nonnull;

// processor to add @Deprecated if the property is marked as deprecated in the model
/* default */ final class DeprecatedProcessor implements DelegatePropertyProcessor {

  /* default */ static final DeprecatedProcessor INSTANCE = new DeprecatedProcessor();

  private DeprecatedProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModelMethod property) {
    if (property.processed().method().getAnnotation(Deprecated.class) != null) {
      property.builder().addAnnotation(Deprecated.class);
    }
  }

}
