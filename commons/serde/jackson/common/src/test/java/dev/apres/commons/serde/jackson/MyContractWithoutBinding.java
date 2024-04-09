package dev.apres.scaffolding.serde.jackson;

import dev.apres.scaffolding.serde.MyContract;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

@JacksonTypeInfo
interface MyContractWithoutBinding extends MyContract {}
