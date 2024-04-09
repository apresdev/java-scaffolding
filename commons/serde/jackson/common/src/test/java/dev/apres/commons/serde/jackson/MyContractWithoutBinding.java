package dev.apres.commons.serde.jackson;

import dev.apres.commons.serde.MyContract;
import dev.apres.commons.serde.jackson.polymorphism.JacksonTypeInfo;

@JacksonTypeInfo
interface MyContractWithoutBinding extends MyContract {}
