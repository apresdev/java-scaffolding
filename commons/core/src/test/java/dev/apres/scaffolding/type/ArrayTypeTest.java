package dev.apres.scaffolding.type;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class ArrayTypeTest extends BaseTest implements TestModelObject<ArrayType> {

  @Override
  public InstanceWrapper<ArrayType> instances() {
    return new InstanceWrapper<>(
        () -> new ArrayType(SimpleType.STRING),
        new ArrayType(SimpleType.NUMBER)
    );
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(instances().instance1().name()).isEqualTo("STRING[]");
  }

  @Test
  void testJavaType() throws Exception {
    Truth.assertThat(instances().instance1().javaType()).isEqualTo(Iterable.class);
  }

  @Test
  void testElementType() throws Exception {
    Truth.assertThat(instances().instance1().elementType()).isEqualTo(SimpleType.STRING);
    Truth.assertThat(instances().otherInstance().elementType()).isEqualTo(SimpleType.NUMBER);
  }

  @Test
  void testArguments() throws Exception {
    Truth.assertThat(instances().instance1().arguments()).containsExactly(SimpleType.STRING);
  }

  @Test
  void testForArguments() throws Exception {
    Truth.assertThat(instances().instance1().forArguments(List.of(SimpleType.NUMBER)).arguments()).containsExactly(SimpleType.NUMBER);
  }

  @Test
  void testForBadArguments() throws Exception {
    Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> instances().instance1().forArguments(List.of(SimpleType.STRING, SimpleType.NUMBER))
    );
  }

  @Test
  void testCastNull() throws Exception {
    Truth.assertThat((Iterable<?>) ArrayType.ARRAY_TYPE.cast(null)).isNull();
  }

  @Test
  void testCastList() throws Exception {
    List<String> list = List.of("a", "b", "c");
    Collection<String> cast = ArrayType.ARRAY_TYPE.cast(list);
    Truth.assertThat(cast).containsExactly("a", "b", "c");
    Assertions.assertThrows(UnsupportedOperationException.class, () -> cast.add("d"));
  }

  @Test
  void testCastListOfLists() throws Exception {
    List<List<String>> list = List.of(List.of("a", "b"), List.of("c"));
    List<List<String>> cast = ArrayType.ARRAY_TYPE.cast(list);
    Truth.assertThat(cast).containsExactly(List.of("a", "b"), List.of("c"));
    Assertions.assertThrows(UnsupportedOperationException.class, () -> cast.add(List.of("d")));
  }

  @Test
  void testCastListWithNullValues() throws Exception {
    List<String> list = Lists.newArrayList();
    list.add("a");
    list.add(null);
    list.add("c");
    Collection<String> cast = ArrayType.ARRAY_TYPE.cast(list);
    Truth.assertThat(cast).containsExactly("a", null, "c");
    Assertions.assertThrows(UnsupportedOperationException.class, () -> cast.add("d"));
  }

  @Test
  void testCastString() throws Exception {
    Truth.assertThat((Iterable<?>) ArrayType.ARRAY_TYPE.cast("[a, b, c]")).containsExactly("a", "b", "c");
  }

  @Test
  void testCastNonArrayString() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> ArrayType.ARRAY_TYPE.cast("a, b, b"));
  }

  @Test
  void testCastElements() throws Exception {
    List<String> list = List.of("1", "2", "3");
    Truth.assertThat((Iterable<?>) new ArrayType(SimpleType.NUMBER).cast(list))
        .containsExactly(BigDecimal.valueOf(1L), BigDecimal.valueOf(2L), BigDecimal.valueOf(3L));
  }

  @Test
  void testCastArray() throws Exception {
    Truth.assertThat((Iterable<?>) new ArrayType(SimpleType.NUMBER).cast(new int[] { 1, 2, 3 }))
        .containsExactly(1, 2, 3);
  }

  @Test
  void testCastNotList() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> ArrayType.ARRAY_TYPE.cast(new Object()));
  }

  @Test
  void testCastBadElements() throws Exception {
    List<String> list = List.of("1", "a", "b");
    Assertions.assertThrows(TypeException.class, () -> new ArrayType(SimpleType.NUMBER).cast(list));
  }

}
