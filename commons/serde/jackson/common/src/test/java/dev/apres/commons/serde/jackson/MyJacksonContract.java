package dev.apres.scaffolding.serde.jackson;

import dev.apres.scaffolding.serde.MyContract;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

@JacksonTypeInfo(defaultImplementation = MyContractImpl1.class)
public interface MyJacksonContract extends MyContract {}
