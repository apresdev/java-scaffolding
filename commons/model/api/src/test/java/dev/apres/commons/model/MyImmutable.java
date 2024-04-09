package dev.apres.scaffolding.model;

import org.immutables.value.Value.Immutable;

import dev.apres.scaffolding.immutable.ModelStyle;

@Immutable
@ModelStyle
public interface MyImmutable {

  String value();

  @Immutable
  interface MyInnerImmutable {

    int num();

  }

}
