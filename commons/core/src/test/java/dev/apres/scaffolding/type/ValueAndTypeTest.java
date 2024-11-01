package dev.apres.scaffolding.type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.test.BaseTest;

@SuppressWarnings("PMD.CouplingBetweenObjects")
class ValueAndTypeTest extends BaseTest implements TestDates {

  enum TestEnum1 {
    A
  }

  enum TestEnum2 {
    A {
      public String value() {
        return "a";
      }
    }
  }

  @Test
  void testInferNull() throws Exception {
    Truth.assertThat(ValueAndType.inferType(null))
        .isEqualTo(new ValueAndType(null, NullType.INSTANCE));
  }

  @Test
  void testInferValueAndType() throws Exception {
    ValueAndType vt = new ValueAndType("string", SimpleType.STRING);
    Truth.assertThat(ValueAndType.inferType(vt))
        .isSameInstanceAs(vt);
  }

  @Test
  void testInferString() throws Exception {
    Truth.assertThat(ValueAndType.inferType("string"))
        .isEqualTo(new ValueAndType("string", SimpleType.STRING, "string"));
  }

  @Test
  void testInferQuotedString() throws Exception {
    Truth.assertThat(ValueAndType.inferType("\"string\""))
        .isEqualTo(new ValueAndType("string", SimpleType.STRING, "\"string\""));
  }

  @Test
  void testInferEmptyString() throws Exception {
    Truth.assertThat(ValueAndType.inferType(""))
        .isEqualTo(new ValueAndType("", SimpleType.STRING, ""));
  }

  @Test
  void testInferBoolean() throws Exception {
    Truth.assertThat(ValueAndType.inferType(true))
        .isEqualTo(new ValueAndType(true, SimpleType.BOOLEAN));
  }

  @ParameterizedTest
  @MethodSource("numbers")
  void testInferNumber(Number number) throws Exception {
    Truth.assertThat(ValueAndType.inferType(number))
        .isEqualTo(new ValueAndType(number, SimpleType.NUMBER));
  }

  @ParameterizedTest
  @MethodSource("dates")
  void testInferDate(TemporalAccessor date) throws Exception {
    Truth.assertThat(ValueAndType.inferType(date))
        .isEqualTo(new ValueAndType(date, SimpleType.DATE_TIME));
  }

  @Test
  void testInferByteArray() throws Exception {
    byte[] bytes = { 1, 2, 3 };
    Truth.assertThat(ValueAndType.inferType(bytes))
        .isEqualTo(new ValueAndType(bytes, SimpleType.BINARY));
  }

  @Test
  void testInferObject() throws Exception {
    MyObject obj = new MyObject();
    Truth.assertThat(ValueAndType.inferType(obj))
        .isEqualTo(new ValueAndType(obj, new ObjectType(MyObject.class)));
  }

  @Test
  void testInferOptional() throws Exception {
    Truth.assertThat(ValueAndType.inferType(Optional.of("string")))
        .isEqualTo(new ValueAndType("string", SimpleType.STRING, "string"));
  }

  @Test
  void testInferEmptyOptional() throws Exception {
    Truth.assertThat(ValueAndType.inferType(Optional.empty()))
        .isEqualTo(new ValueAndType(null, NullType.INSTANCE));
  }

  @Test
  void testInferEnum1() throws Exception {
    Truth.assertThat(ValueAndType.inferType(TestEnum1.A))
        .isEqualTo(new ValueAndType(TestEnum1.A, new EnumType<>(TestEnum1.class)));
  }

  @Test
  void testInferEnum2() throws Exception {
    Truth.assertThat(ValueAndType.inferType(TestEnum2.A))
        .isEqualTo(new ValueAndType(TestEnum2.A, new EnumType<>(TestEnum2.class)));
  }

  @Test
  void testInferUuidAsString() throws Exception {
    UUID uuid = UUID.randomUUID();
    Truth.assertThat(ValueAndType.inferType(uuid.toString()))
        .isEqualTo(new ValueAndType(uuid.toString(), SimpleType.STRING, uuid.toString()));
  }

  @Test
  void testInferEmptyList() throws Exception {
    Truth.assertThat(ValueAndType.inferType(List.of()))
        .isEqualTo(new ValueAndType(List.of(), new ArrayType(NullType.INSTANCE)));
  }

  @Test
  void testInferList() throws Exception {
    Truth.assertThat(ValueAndType.inferType(List.of(1, 2, 3)))
        .isEqualTo(new ValueAndType(List.of(1, 2, 3), new ArrayType(SimpleType.NUMBER)));
  }

  @Test
  void testInferListWithNullValues() throws Exception {
    List<Object> list = Lists.newArrayList();
    list.add(null);
    list.add(Optional.empty());
    list.add("a");
    list.add("b");
    Truth.assertThat(ValueAndType.inferType(list))
        .isEqualTo(new ValueAndType(list, new ArrayType(SimpleType.STRING)));
  }

  @Test
  void testInferArray() throws Exception {
    Truth.assertThat(ValueAndType.inferType(new int[] { 1, 2, 3 }))
        .isEqualTo(new ValueAndType(List.of(1, 2, 3), new ArrayType(SimpleType.NUMBER)));
  }

  @Test
  void testInferEmptyDict() throws Exception {
    Truth.assertThat(ValueAndType.inferType(Map.of()))
        .isEqualTo(new ValueAndType(Map.of(), new DictType(NullType.INSTANCE, NullType.INSTANCE)));
  }

  @Test
  void testInferDict() throws Exception {
    Map<String, Number> map = Map.of("k1", 1, "k2", 2);
    Truth.assertThat(ValueAndType.inferType(map))
        .isEqualTo(new ValueAndType(map, new DictType(SimpleType.STRING, SimpleType.NUMBER)));
  }

  @Test
  void testInferDictWithNullKey() throws Exception {
    Map<String, Number> map = Maps.newHashMap();
    map.put(null, 0);
    map.put("k1", 1);
    map.put("k2", 2);
    Truth.assertThat(ValueAndType.inferType(map))
        .isEqualTo(new ValueAndType(map, new DictType(SimpleType.STRING, SimpleType.NUMBER)));
  }

  @Test
  void testInferDictWithNullValue() throws Exception {
    Map<String, Number> map = Maps.newHashMap();
    map.put("k0", null);
    map.put("k1", 1);
    map.put("k2", 2);
    Truth.assertThat(ValueAndType.inferType(map))
        .isEqualTo(new ValueAndType(map, new DictType(SimpleType.STRING, SimpleType.NUMBER)));
  }

  @ParameterizedTest
  @MethodSource("booleanStrings")
  void testInferParsedBoolean(String value, Boolean parsed) throws Exception {
    Truth.assertThat(ValueAndType.inferType(value))
        .isEqualTo(new ValueAndType(parsed, SimpleType.BOOLEAN, value));
  }

  @ParameterizedTest
  @MethodSource("numberStrings")
  void testInferParsedNumber(String value, BigDecimal parsed) throws Exception {
    Truth.assertThat(ValueAndType.inferType(value))
        .isEqualTo(new ValueAndType(parsed, SimpleType.NUMBER, value));
  }

  @ParameterizedTest
  @MethodSource("dateStrings")
  void testInferParsedDate(String value, ZonedDateTime parsed) throws Exception {
    Truth.assertThat(ValueAndType.inferType(value))
        .isEqualTo(new ValueAndType(parsed, SimpleType.DATE_TIME, value));
  }

  @Test
  void testInferParsedUuid() throws Exception {
    UUID uuid = UUID.randomUUID();
    Truth.assertThat(ValueAndType.inferType(uuid.toString(), SimpleType.UUID, SimpleType.STRING))
        .isEqualTo(new ValueAndType(uuid, SimpleType.UUID, uuid.toString()));
  }

  @Test
  void testInferParseAsObject() throws Exception {
    Truth.assertThat(ValueAndType.inferType("abc", ObjectType.OBJECT_TYPE))
        .isEqualTo(new ValueAndType("abc", new ObjectType(String.class), "abc"));
  }

  @Test
  void testTryParseAsUuid() throws Exception {
    String string = "not a uuid";
    Truth.assertThat(ValueAndType.inferType(string, SimpleType.UUID, SimpleType.STRING))
        .isEqualTo(new ValueAndType(string, SimpleType.STRING, string));
  }

  @Test
  void testInferParsedArray() throws Exception {
    Truth.assertThat(ValueAndType.inferType("[a, b, c]"))
        .isEqualTo(new ValueAndType(List.of("a", "b", "c"), new ArrayType(SimpleType.STRING), "[a, b, c]"));
  }

  @Test
  void testCannotInfer() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> ValueAndType.inferType(new Object(), SimpleType.BOOLEAN));
  }

  @Test
  void testCannotParse() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> ValueAndType.inferType("bad", SimpleType.BOOLEAN));
  }

  @ParameterizedTest
  @MethodSource("typeFor")
  void testTypeFor(Class<?> type, ValueType valueType) throws Exception {
    Truth.assertThat(ValueAndType.typeFor(type)).isEqualTo(valueType);
  }

  @ParameterizedTest
  @MethodSource("parameterizedTypeFor")
  void testParameterizedTypeFor(Class<?> type, List<ValueType> arguments, ValueType valueType) throws Exception {
    Truth.assertThat(ValueAndType.parameterizedTypeFor(type, arguments)).isEqualTo(valueType);
  }

  private static Stream<Arguments> numbers() {
    return Stream.<Arguments>builder()
        .add(Arguments.of((short) 1))
        .add(Arguments.of(2))
        .add(Arguments.of(3L))
        .add(Arguments.of(4.5f))
        .add(Arguments.of(6.7))
        .add(Arguments.of(BigInteger.valueOf(8L)))
        .add(Arguments.of(BigDecimal.valueOf(9.1)))
        .build();
  }

  private static Stream<Arguments> dates() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(ZonedDateTime.now()))
        .add(Arguments.of(LocalDateTime.now()))
        .add(Arguments.of(LocalDate.now()))
        .add(Arguments.of(LocalTime.now()))
        .add(Arguments.of(Instant.now()))
        .build();
  }

  private static Stream<Arguments> booleanStrings() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("true", Boolean.TRUE))
        .add(Arguments.of("false", Boolean.FALSE))
        .add(Arguments.of("TRUE", Boolean.TRUE))
        .add(Arguments.of("FALSE", Boolean.FALSE))
        .build();
  }

  private static Stream<Arguments> numberStrings() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("123", BigDecimal.valueOf(123)))
        .add(Arguments.of("123.45", BigDecimal.valueOf(123.45)))
        .add(Arguments.of("123,456.78", BigDecimal.valueOf(123_456.78)))
        .build();
  }

  private static Stream<Arguments> dateStrings() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(MOCK_DATE, MOCK_ZDT))
        .add(Arguments.of("2009-02-13T23:31:30.123000000Z", MOCK_ZDT))
        .add(Arguments.of("2009-02-13T18:31:30.123-05:00", MOCK_ZDT.withZoneSameInstant(ZoneId.of("-05:00"))))
        .add(Arguments.of("Fri, 13 Feb 2009 23:31:30 GMT", MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS)))
        .add(Arguments.of("Fri, 13 Feb 2009 18:31:30 -0500", MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS).withZoneSameInstant(ZoneId.of("-05:00"))))
        .build();
  }

  private static Stream<Arguments> typeFor() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(String.class, SimpleType.STRING))
        .add(Arguments.of(Short.class, NumberType.SHORT))
        .add(Arguments.of(short.class, NumberType.SHORT))
        .add(Arguments.of(Integer.class, NumberType.INT))
        .add(Arguments.of(int.class, NumberType.INT))
        .add(Arguments.of(Long.class, NumberType.LONG))
        .add(Arguments.of(long.class, NumberType.LONG))
        .add(Arguments.of(BigInteger.class, NumberType.BIG_INTEGER))
        .add(Arguments.of(Float.class, NumberType.FLOAT))
        .add(Arguments.of(float.class, NumberType.FLOAT))
        .add(Arguments.of(Double.class, NumberType.DOUBLE))
        .add(Arguments.of(double.class, NumberType.DOUBLE))
        .add(Arguments.of(BigDecimal.class, NumberType.BIG_DECIMAL))
        .add(Arguments.of(Boolean.class, SimpleType.BOOLEAN))
        .add(Arguments.of(boolean.class, SimpleType.BOOLEAN))
        .add(Arguments.of(UUID.class, SimpleType.UUID))
        .add(Arguments.of(ZonedDateTime.class, DateType.ZONED_DATE_TIME))
        .add(Arguments.of(LocalDate.class, DateType.DATE))
        .add(Arguments.of(LocalTime.class, DateType.TIME))
        .add(Arguments.of(byte[].class, SimpleType.BINARY))
        .add(Arguments.of(Iterable.class, ArrayType.ARRAY_TYPE))
        .add(Arguments.of(Set.class, ArrayType.ARRAY_TYPE))
        .add(Arguments.of(List.class, ArrayType.ARRAY_TYPE))
        .add(Arguments.of(Map.class, DictType.DICT_TYPE))
        .add(Arguments.of(TestEnum1.class, new EnumType<>(TestEnum1.class)))
        .add(Arguments.of(MyObject.class, new ObjectType(MyObject.class)))
        .build();
  }

  private static Stream<Arguments> parameterizedTypeFor() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(List.class, List.of(SimpleType.STRING), new ArrayType(SimpleType.STRING)))
        .add(Arguments.of(Map.class, List.of(SimpleType.STRING, SimpleType.NUMBER), new DictType(SimpleType.STRING, SimpleType.NUMBER)))
        .add(Arguments.of(
            MyParameterizedObject.class,
            List.of(SimpleType.STRING, NumberType.INT, SimpleType.BOOLEAN),
            new ParameterizedObjectType(MyParameterizedObject.class, List.of(SimpleType.STRING, NumberType.INT, SimpleType.BOOLEAN))
        ))
        .build();
  }

  private static class MyObject {}

  private static class MyParameterizedObject<A, B, C> {}

}
