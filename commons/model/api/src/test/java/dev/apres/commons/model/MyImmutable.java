package dev.apres.commons.model;

import org.immutables.value.Value.Immutable;

import dev.apres.commons.immutable.ModelStyle;

@Immutable
@ModelStyle
public interface MyImmutable {

  String value();

  @Immutable
  interface MyInnerImmutable {

    int num();

  }

}
