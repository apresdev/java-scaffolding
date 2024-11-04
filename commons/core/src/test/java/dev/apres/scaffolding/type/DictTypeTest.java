package dev.apres.scaffolding.type;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class DictTypeTest extends BaseTest implements TestModelObject<DictType> {

  @Override
  public InstanceWrapper<DictType> instances() {
    return new InstanceWrapper<>(
        () -> new DictType(ObjectType.OBJECT_TYPE),
        new DictType(NumberType.INT, SimpleType.STRING)
    );
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(instances().instance1().name()).isEqualTo("Dict<STRING, ObjectType[type=class java.lang.Object]>");
    Truth.assertThat(instances().otherInstance().name()).isEqualTo("Dict<INT, STRING>");
  }

  @Test
  void testArguments() throws Exception {
    Truth.assertThat(instances().instance1().arguments()).containsExactly(SimpleType.STRING, ObjectType.OBJECT_TYPE);
  }

  @Test
  void testForArguments() throws Exception {
    Truth.assertThat(instances().instance1().forArguments(List.of(SimpleType.NUMBER, SimpleType.STRING)).arguments())
        .containsExactly(SimpleType.NUMBER, SimpleType.STRING);
  }

  @Test
  void testForMissingArguments() throws Exception {
    Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> instances().instance1().forArguments(List.of(SimpleType.STRING))
    );
  }

  @Test
  void testForTooManyArguments() throws Exception {
    Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> instances().instance1().forArguments(List.of(SimpleType.STRING, SimpleType.NUMBER, SimpleType.BOOLEAN))
    );
  }

  @Test
  void testCastNull() throws Exception {
    Object obj = DictType.DICT_TYPE.cast(null);
    Truth.assertThat(obj).isNull();
  }

  @Test
  void testCast() throws Exception {
    Truth.assertThat((Map<?, ?>) new DictType(SimpleType.STRING, SimpleType.NUMBER).cast(Map.of(
            1, "1",
            2, "2"
        )))
        .containsExactly("1", BigDecimal.valueOf(1L), "2", BigDecimal.valueOf(2L));
  }

  @Test
  void testCastNotDict() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> DictType.DICT_TYPE.cast(new Object()));
  }

  @Test
  void testCastBadKeys() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new DictType(SimpleType.NUMBER, SimpleType.STRING).cast(Map.of("k", "v")));
  }

  @Test
  void testCastBadValues() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new DictType(SimpleType.STRING, SimpleType.NUMBER).cast(Map.of("k", "v")));
  }

}
