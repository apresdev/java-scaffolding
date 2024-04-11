package dev.apres.scaffolding.model.generator;

import javax.annotation.Nonnull;

// internal processor that the top-level processor invokes for every generated model property
@FunctionalInterface
/* default */ interface DelegatePropertyProcessor {

  void process(@Nonnull GeneratedModelMethod property);

}
