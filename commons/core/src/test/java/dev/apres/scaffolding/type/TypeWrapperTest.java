package dev.apres.scaffolding.type;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.immutable.TestImmutable;
import dev.apres.scaffolding.test.BaseTest;

class TypeWrapperTest extends BaseTest implements TestImmutable<TypeWrapper> {

  @Override
  public InstanceWrapper<TypeWrapper> instances() {
    return new InstanceWrapper<>(
        () -> TypeWrapper.of(Map.class, String.class, Object.class),
        TypeWrapper.of(List.class, String.class)
    );
  }

  @Test
  void testEmpty() throws Exception {
    TypeWrapper type = TypeWrapper.empty();
    Truth.assertThat(type.baseType()).isEqualTo(Object.class);
    Truth.assertThat(type.parameterTypes()).isEmpty();
  }

  @Test
  void testToString() throws Exception {
    TypeWrapper type = TypeWrapper.builder(Map.class)
        .addParameter(String.class)
        .addParameter(TypeWrapper.of(List.class, String.class))
        .build();
    Truth.assertThat(type.toString()).isEqualTo("interface java.util.Map<java.lang.String, interface java.util.List<java.lang.String>>");
  }

  @Test
  void testMissingMapParameters() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> TypeWrapper.of(Map.class, String.class));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Invalid number of parameters for interface java.util.Map, expecting 2, got 1");
  }

  @Test
  void testTooManyListParameters() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> TypeWrapper.of(List.class, String.class, Object.class)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Invalid number of parameters for interface java.util.List, expecting 1, got 2");
  }

  @Test
  void testUnexpectedParameters() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> TypeWrapper.of(Object.class, String.class));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Invalid number of parameters for class java.lang.Object, expecting 0, got 1");
  }

  @Test
  void testBuilderWithType() throws Exception {
    Type type = Object.class;
    Truth.assertThat(TypeWrapper.builder(type).build())
        .isEqualTo(TypeWrapper.of(Object.class));
  }

  @Test
  void testInvalidType() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> TypeWrapper.builder(mock(ParameterizedType.class)));
  }

}
