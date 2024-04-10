package dev.apres.scaffolding.serde.jackson;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value.Immutable;

import dev.apres.scaffolding.immutable.ModelStyle;
import dev.apres.scaffolding.serde.MyImmutable;

@Immutable
@JsonSerialize
@ModelStyle
public interface MyJacksonImmutable extends MyImmutable {}
