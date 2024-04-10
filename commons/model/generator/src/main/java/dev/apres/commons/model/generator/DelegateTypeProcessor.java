package dev.apres.scaffolding.model.generator;

import javax.annotation.Nonnull;

// internal processor that the top-level processor invokes for every generated type
@FunctionalInterface
/* default */ interface DelegateTypeProcessor {

  void process(@Nonnull GeneratedModel modelType);

}
