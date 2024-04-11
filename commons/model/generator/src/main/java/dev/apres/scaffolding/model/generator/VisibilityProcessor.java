package dev.apres.scaffolding.model.generator;

import javax.annotation.Nonnull;
import javax.lang.model.element.Modifier;

import dev.apres.scaffolding.model.annotation.Model.Visibility;

// internal processor to set the visibility of the generated type
/* default */ final class VisibilityProcessor implements DelegateTypeProcessor {

  /* default */ static final VisibilityProcessor INSTANCE = new VisibilityProcessor();

  private VisibilityProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModel modelType) {
    // if the processed type is public and the model annotation requests to preserve the visibility, then apply it
    // otherwise, the generated type will be package-protected
    if (modelType.processed().annotation().visibility() == Visibility.SAME
        && modelType.processed().type().getModifiers().contains(Modifier.PUBLIC)) {
      modelType.builder().addModifiers(Modifier.PUBLIC);
    }
  }

}
