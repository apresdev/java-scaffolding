package io.lavyzon.commons.serde.jackson;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value.Immutable;

import io.lavyzon.commons.immutable.ModelStyle;
import io.lavyzon.commons.serde.MyImmutable;

@Immutable
@JsonSerialize
@ModelStyle
public interface MyJacksonImmutable extends MyImmutable {}
