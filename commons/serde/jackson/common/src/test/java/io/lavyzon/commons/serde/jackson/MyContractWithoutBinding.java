package io.lavyzon.commons.serde.jackson;

import io.lavyzon.commons.serde.MyContract;
import io.lavyzon.commons.serde.jackson.polymorphism.JacksonTypeInfo;

@JacksonTypeInfo
interface MyContractWithoutBinding extends MyContract {}
