package io.lavyzon.commons.model;

import org.immutables.value.Value.Immutable;

import io.lavyzon.commons.immutable.ModelStyle;

@Immutable
@ModelStyle
public interface MyImmutable {

  String value();

  @Immutable
  interface MyInnerImmutable {

    int num();

  }

}
