package dev.apres.commons.serde.jackson;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value.Immutable;

import dev.apres.commons.immutable.ModelStyle;
import dev.apres.commons.serde.MyImmutable;

@Immutable
@JsonSerialize
@ModelStyle
public interface MyJacksonImmutable extends MyImmutable {}
