package dev.apres.scaffolding.message;

import javax.annotation.Nonnull;

import org.immutables.value.Value.Immutable;

import dev.apres.scaffolding.util.Loop;

@Immutable
public interface SimpleMessage extends ParameterizedMessage {

  @Nonnull
  static ParameterizedMessage of(@Nonnull String pattern, Object... parameters) {
    return _SimpleMessage
        .builder()
        .pattern(pattern)
        .parameters(Loop.map(parameters, Messages::nonNull))
        .build();
  }

}
