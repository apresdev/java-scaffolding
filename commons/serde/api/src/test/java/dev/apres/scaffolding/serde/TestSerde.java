package dev.apres.scaffolding.serde;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.io.OutputStreamSupplier;
import dev.apres.scaffolding.serde.Deserializer.ByteSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.SerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serializer.SerializedOutput;
import dev.apres.scaffolding.type.TypeWrapper;
import dev.apres.scaffolding.type.comparator.TestComparisons;
import dev.apres.scaffolding.util.Loop;

@TestInstance(Lifecycle.PER_CLASS)
public interface TestSerde extends TestDates {

  AtomicBoolean STREAM_CLOSED = new AtomicBoolean();

  enum TestEnum {
    ABC, DEF
  }

  Serde serde();

  String string();

  String emptyString();

  String number();

  String real();

  String bigInteger();

  String bool();

  String enumeration();

  String date();

  String dates();

  String rfc1123Date();

  String dateInZone();

  String localDate();

  String optional();

  String list();

  String emptyList();

  String listWithEmptyString();

  String map();

  String emptyMap();

  String mapWithEmptyValues();

  String mapWithNullOrEmptyValuesIncluded();

  String mapWithKeyDates();

  String pojo();

  MyImmutable immutablePojo();

  Class<?> immutableBaseClass();

  Class<?> immutableImplClass();

  String mapOfPojos();

  String listOfPojos();

  String genericType();

  Class<?> polymorphicContract();

  MyContract polymorphicType1();

  MyContract polymorphicType2();

  String polymorphicMap();

  String polymorphicWithoutType();

  Class<?> polymorphicContractWithoutBinding();

  MyContract polymorphicTypeWithoutBinding1();

  MyContract polymorphicTypeWithoutBinding2();

  String polymorphicMapWithoutBinding();

  String pretty();

  String badInput();

  default String record() {
    return pojo();
  }

  default String immutable() {
    return pojo();
  }

  default String deserializeToBadTypeMessage() {
    return "Cannot construct instance of `dev.apres.scaffolding.serde.MyPojo` (although at least one Creator exists): "
           + "no String-argument constructor/factory method to deserialize from String value ('string')";
  }

  @BeforeEach
  default void beforeEachSerializer() throws Exception {
    STREAM_CLOSED.set(false);
  }

  @ParameterizedTest(name = "test={0}, output={1}")
  @MethodSource("allTestCases")
  default void testSerializer(
      String testName,
      String output,
      TestCase test,
      Function<? super SerializedOutput, Object> serializedOutput,
      Function<? super TestCase, Object> expected,
      Supplier<SerializedInput> serializedInput
  ) {
    SerializedOutput serialized = serde().serialize(test.value(), test.serContext());
    Truth.assertThat(serializedOutput.apply(serialized)).isEqualTo(expected.apply(test));
  }

  @Test
  default void testSerializeToBadStream() throws Exception {
    OutputStream badStream = new OutputStream() {
      @Override
      public void write(int b) throws IOException {
        throw new IOException("error");
      }
    };
    Assertions.assertThrows(SerdeException.class, () -> serde().serialize("string").writeTo(IoSuppliers.from(badStream)));
  }

  @ParameterizedTest(name = "test={0}, input={1}")
  @MethodSource("allTestCases")
  default void testDeserializer(
      String testName,
      String input,
      TestCase test,
      Function<? super SerializedOutput, Object> serializedOutput,
      Function<? super TestCase, Object> expected,
      Supplier<? extends SerializedInput> serializedInput
  ) {
    Object deserialized = serde().deserialize(serializedInput.get(), test.deserContext());
    TestComparisons.assertEqual(deserialized, test.deserializedValue());
    assertInputStreamClosed(input);
  }

  @ParameterizedTest(name = "input={0}")
  @MethodSource("badSerializedInputs")
  default void testDeserializeBadInput(String input, Supplier<? extends SerializedInput> serializedInput) throws Exception {
    Assertions.assertThrows(SerdeException.class, () -> serde().deserialize(serializedInput.get()));
    assertInputStreamClosed(input);
  }

  @ParameterizedTest(name = "input={0}")
  @MethodSource("badRequestedTypeInputs")
  default void testDeserializeBadRequestedType(String input, Supplier<? extends SerializedInput> serializedInput) throws Exception {
    Assertions.assertThrows(
        SerdeException.class,
        () -> serde().deserialize(serializedInput.get(), DeserializationContext.of(TypeWrapper.of(List.class, String.class)))
    );
    assertInputStreamClosed(input);
  }

  @Test
  default void testDeserializeLowerCaseEnum() throws Exception {
    TestEnum value = serde().deserialize(new StringSerializedInput(enumeration().toLowerCase(Locale.ROOT)), TypeWrapper.of(TestEnum.class));
    Truth.assertThat(value).isEqualTo(TestEnum.ABC);
  }

  @Test
  default void testDateTimeZone() throws Exception {
    Map<String, ZonedDateTime> maps = Maps.newLinkedHashMap();
    maps.put("UTC", MOCK_ZDT);
    maps.put("EST", DATES.toZone(MOCK_ZDT, EST));
    String serialized = serde().serialize(maps).asString();
    Truth.assertThat(serialized).isEqualTo(dates());
    Map<String, ZonedDateTime> deserialized = serde().deserialize(
        new StringSerializedInput(serialized),
        TypeWrapper.of(Map.class, String.class, ZonedDateTime.class)
    );
    // dates are serialized in UTC, regardless of their time zone, so when de-serializing, we end up with UTC dates
    Truth.assertThat(deserialized).containsExactly("UTC", MOCK_ZDT, "EST", MOCK_ZDT);
  }

  @Test
  default void testDeserializeWithTimeZone() throws Exception {
    ZonedDateTime date = serde().deserialize(
        new StringSerializedInput(dateInZone()),
        DeserializationContext.of(TypeWrapper.of(ZonedDateTime.class)).withTimeZone(EST)
    );
    Truth.assertThat(date).isEqualTo(DATES.toZone(date, EST));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
          "some text in different languages",
          "بعض النصوص بلغات مختلفة", // Arabic
          "異なる言語のテキスト", // Japanese
          "一些不同语言的文本", // Chinese
          "다른 언어로 된 일부 텍스트", // Korean
          "Текст на разных языках", // Russian
          "ข้อความบางส่วนในภาษาต่างๆ", // Thai
          "Một số văn bản bằng các ngôn ngữ khác nhau", // Vietnamese
          "טקסט מסוים בשפות שונות", // Hebrew
          "विभिन्न भाषाओं में कुछ पाठ" // Hindi
      }
  )
  default void testEncoding(String value) throws Exception {
    Serde serde = serde();
    byte[] serialized = serde.serialize(value).asBytes();
    String deserialized = serde.deserialize(new ByteSerializedInput(serialized), String.class);
    Truth.assertThat(deserialized).isEqualTo(value);
  }

  @Test
  default void testAppendToStream() throws Exception {
    TestCase test = new TestCase("string", string());
    ByteArrayOutputStream stream = outputStream();
    serde().serialize(test.value(), SerializationContext.of().withCloseStream(false)).writeTo(IoSuppliers.from(stream));
    Truth.assertThat(stream.toByteArray()).isEqualTo(test.serializedBytes());
    Truth.assertThat(STREAM_CLOSED.get()).isFalse();
  }

  default Stream<Arguments> allTestCases() {
    Stream.Builder<Arguments> stream = Stream.builder();
    addTestCase(stream, "string", new TestCase("string", string(), DeserializationContext.of(TypeWrapper.of(String.class))));
    addTestCase(stream, "number", new TestCase(123, number(), DeserializationContext.of(TypeWrapper.of(Integer.class))));
    addTestCase(stream, "real", new TestCase(1.23, real(), DeserializationContext.of(TypeWrapper.of(Double.class))));
    addTestCase(stream, "bigInteger", new TestCase(
        BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.TWO),
        bigInteger(),
        DeserializationContext.of(TypeWrapper.of(BigInteger.class))
    ));
    addTestCase(stream, "bool", new TestCase(true, bool(), DeserializationContext.of(TypeWrapper.of(Boolean.class))));
    addTestCase(stream, "enum", new TestCase(TestEnum.ABC, enumeration(), DeserializationContext.of(TypeWrapper.of(TestEnum.class))));

    addTestCase(stream, "dates", new TestCase(MOCK_ZDT, date(), DeserializationContext.of(TypeWrapper.of(ZonedDateTime.class))));
    addTestCase(stream, "rfc1123Date", new TestCase(
        MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS),
        rfc1123Date(),
        SerializationContext.of().withDateTimeFormatter(DateTimeFormatter.RFC_1123_DATE_TIME),
        DeserializationContext.of(TypeWrapper.of(ZonedDateTime.class))
            .withDateTimeFormatter(DateTimeFormatter.RFC_1123_DATE_TIME)
    ));
    addTestCase(stream, "dateInZone", new TestCase(
        MOCK_ZDT,
        dateInZone(),
        SerializationContext.of().withTimeZone(EST),
        DeserializationContext.of(TypeWrapper.of(ZonedDateTime.class))
    ));
    addTestCase(stream, "localDate", new TestCase(
        LocalDateTime.now(CLOCK),
        localDate(),
        DeserializationContext.of(TypeWrapper.of(LocalDateTime.class))
    ));
    addTestCase(stream, "mapWithKeyDates", new TestCase(
        Map.of(MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS), "now"),
        mapWithKeyDates(),
        SerializationContext.of().withDateTimeFormatter(DateTimeFormatter.RFC_1123_DATE_TIME),
        DeserializationContext.of(TypeWrapper.of(Map.class, ZonedDateTime.class, String.class))
            .withDateTimeFormatter(DateTimeFormatter.RFC_1123_DATE_TIME)
    ));

    addTestCase(stream, "optional", new TestCase(
        Optional.of("value"),
        optional(),
        DeserializationContext.of(TypeWrapper.of(String.class))
    ));
    addTestCase(stream, "emptyString", new TestCase("", emptyString(), DeserializationContext.of(TypeWrapper.of(String.class))));
    addTestCase(stream, "list", new TestCase(
        List.of("abc", "def", "xyz"),
        list(),
        DeserializationContext.of(TypeWrapper.of(List.class, String.class))
    ));
    addTestCase(stream, "emptyList", new TestCase(
        List.of(),
        emptyList(),
        DeserializationContext.of(TypeWrapper.of(List.class, Object.class))
    ));
    addTestCase(stream, "listWithEmptyString", new TestCase(
        List.of("abc", "", "xyz"),
        listWithEmptyString(),
        DeserializationContext.of(TypeWrapper.of(List.class, String.class))
    ));
    addTestCase(stream, "map", new TestCase(ImmutableMap.of("k1", "v1", "k2", "v2"), map()));
    addTestCase(stream, "emptyMap", new TestCase(Map.of(), emptyMap()));

    Map<String, Object> mapWithEmptyValues = Maps.newLinkedHashMap();
    mapWithEmptyValues.put("k", "v");
    mapWithEmptyValues.put("emptyString", "");
    mapWithEmptyValues.put("nullValue", null);
    mapWithEmptyValues.put("emptyList", List.of());
    mapWithEmptyValues.put("emptyMap", Map.of());
    addTestCase(stream, "mapWithEmptyValues", new TestCase(mapWithEmptyValues, mapWithEmptyValues()));
    addTestCase(stream, "mapWithEmptyValuesIncluded", new TestCase(
        mapWithEmptyValues,
        mapWithNullOrEmptyValuesIncluded(),
        SerializationContext.of().withIncludeNulls(true),
        DeserializationContext.of()
    ));

    MyRecord record1 = new MyRecord("str1", 123, MOCK_ZDT);
    addTestCase(stream, "record", new TestCase(record1, record(), DeserializationContext.of(TypeWrapper.of(MyRecord.class))));
    MyPojo pojo = new MyPojo();
    pojo.setStr("str1");
    pojo.setNum(123);
    pojo.setDate(MOCK_ZDT);
    addTestCase(stream, "pojo", new TestCase(pojo, pojo(), DeserializationContext.of(TypeWrapper.of(MyPojo.class))));
    MyImmutable immutable = immutablePojo();
    addTestCase(stream, "immutable_impl", new TestCase(immutable, immutable(), DeserializationContext.of(TypeWrapper.of(immutableImplClass()))));
    addTestCase(stream, "immutable", new TestCase(immutable, immutable(), DeserializationContext.of(TypeWrapper.of(immutableBaseClass()))));

    MyRecord record2 = new MyRecord("str2", 456, MOCK_ZDT.plusHours(1));
    addTestCase(
        stream,
        "mapOfPojos",
        new TestCase(
            ImmutableMap.of("pojo1", record1, "pojo2", record2),
            mapOfPojos(),
            DeserializationContext.of(TypeWrapper.of(Map.class, String.class, MyRecord.class))
        )
    );
    addTestCase(
        stream,
        "listOfPojos",
        new TestCase(
            List.of(record1, record2),
            listOfPojos(),
            DeserializationContext.of(TypeWrapper.of(List.class, MyRecord.class))
        )
    );

    addTestCase(stream, "genericType", new TestCase(
        new MyGenericType<>(record1),
        genericType(),
        DeserializationContext.of(TypeWrapper.of(MyGenericType.class, MyRecord.class))
    ));

    addTestCase(stream, "polymorphic", new TestCase(
        ImmutableMap.of("type1", polymorphicType1(), "type2", polymorphicType2()),
        polymorphicMap(),
        SerializationContext.of(TypeWrapper.of(Map.class, String.class, polymorphicContract())),
        DeserializationContext.of(TypeWrapper.of(Map.class, String.class, polymorphicContract()))
    ));
    addTestCase(stream, "polymorphicWithoutType", new TestCase(
        Map.of("type1", polymorphicType1()),
        polymorphicWithoutType(),
        DeserializationContext.of(TypeWrapper.of(Map.class, String.class, polymorphicContract()))
    ));

    addTestCase(stream, "polymorphicWithoutBinding", new TestCase(
        ImmutableMap.of("type1", polymorphicTypeWithoutBinding1(), "type2", polymorphicTypeWithoutBinding2()),
        polymorphicMapWithoutBinding(),
        SerializationContext.of(TypeWrapper.of(Map.class, String.class, polymorphicContractWithoutBinding())),
        DeserializationContext.of(TypeWrapper.of(Map.class, String.class, polymorphicContractWithoutBinding()))
    ));

    Map<String, Object> pretty = ImmutableMap.<String, Object>builder()
        .put("string", "str")
        .put("num", 123)
        .put("list", List.of("a", "b", "c"))
        .put("obj", ImmutableMap.of("k1", "v1", "k2", List.of(1, 2, 3)))
        .build();
    addTestCase(stream, "pretty", new TestCase(
        pretty,
        pretty(),
        SerializationContext.of().withPretty(true),
        DeserializationContext.of(TypeWrapper.of(Map.class, String.class, Object.class))
    ));

    return stream.build();
  }

  default Stream<Arguments> badSerializedInputs() {
    Stream.Builder<Arguments> stream = Stream.builder();
    TestCase test = new TestCase("bad input", badInput());
    addSerializedInputs(stream, test);
    return stream.build();
  }

  default Stream<Arguments> badRequestedTypeInputs() {
    Stream.Builder<Arguments> stream = Stream.builder();
    TestCase test = new TestCase("string", string());
    addSerializedInputs(stream, test);
    return stream.build();
  }

  default ByteArrayInputStream inputStream(byte[] data) {
    return new ByteArrayInputStream(data) {
      @Override
      public void close() throws IOException {
        STREAM_CLOSED.set(true);
      }

      @Override
      public String toString() {
        return "test serde input stream";
      }
    };
  }

  private void assertInputStreamClosed(String input) {
    if ("stream".equals(input)) {
      Truth.assertThat(STREAM_CLOSED.get()).isTrue();
    }
  }

  private void addTestCase(Stream.Builder<Arguments> stream, String name, TestCase test) {
    stream.add(Arguments.of(
        name,
        "string",
        test,
        wrap(SerializedOutput::asString),
        wrap(TestCase::serializedString),
        wrap(() -> new StringSerializedInput(test.serializedString()))
    ));
    stream.add(Arguments.of(
        name,
        "bytes", test,
        wrap(SerializedOutput::asBytes),
        wrap(TestCase::serializedBytes),
        wrap(() -> new ByteSerializedInput(test.serializedBytes()))
    ));
    stream.add(Arguments.of(
        name,
        "stream",
        test,
        wrap(this::writeToStreamAndClose),
        wrap(TestCase::serializedBytes),
        wrap(() -> new StreamSerializedInput(IoSuppliers.from(inputStream(test.serializedBytes()))))
    ));
  }

  private void addSerializedInputs(Stream.Builder<Arguments> stream, TestCase test) {
    stream.add(Arguments.of("string", wrap(() -> new StringSerializedInput(test.serializedString()))));
    stream.add(Arguments.of("bytes", wrap(() -> new ByteSerializedInput(test.serializedBytes()))));
    stream.add(Arguments.of("stream", wrap(() -> new StreamSerializedInput(IoSuppliers.from(inputStream(test.serializedBytes()))))));
  }

  private <I, O> Function<I, O> wrap(Function<I, O> function) {
    return function;
  }

  private Supplier<SerializedInput> wrap(Supplier<SerializedInput> supplier) {
    return supplier;
  }

  private byte[] writeToStreamAndClose(SerializedOutput output) {
    ByteArrayOutputStream stream = outputStream();
    OutputStreamSupplier supplier = IoSuppliers.from(stream);
    output.writeTo(supplier);
    Truth.assertThat(STREAM_CLOSED.get()).isTrue();
    return stream.toByteArray();
  }

  private ByteArrayOutputStream outputStream() {
    return new ByteArrayOutputStream() {
      @Override
      public void close() throws IOException {
        STREAM_CLOSED.set(true);
      }
    };
  }

  record TestCase(
      Object value,
      String serializedString,
      byte[] serializedBytes,
      SerializationContext serContext,
      DeserializationContext deserContext
  ) {

    TestCase(Object value, String serializedString) {
      this(value, serializedString, DeserializationContext.of());
    }

    TestCase(Object value, String serializedString, DeserializationContext deserContext) {
      this(value, serializedString, serializedString.getBytes(Defaults.DEFAULT_CHARSET), SerializationContext.of(), deserContext);
    }

    TestCase(Object value, String serializedString, SerializationContext serContext) {
      this(value, serializedString, serializedString.getBytes(Defaults.DEFAULT_CHARSET), serContext, DeserializationContext.of());
    }

    TestCase(Object value, String serializedString, SerializationContext serContext, DeserializationContext deserContext) {
      this(value, serializedString, serializedString.getBytes(Defaults.DEFAULT_CHARSET), serContext, deserContext);
    }

    Object deserializedValue() {
      if (value instanceof Map<?, ?> map && !serContext.includeNulls()) {
        return Loop.filterByValue(map, this::isNotEmpty);
      }
      if (value instanceof Optional<?> optional) {
        return optional.orElse(null);
      }
      return value;
    }

    private boolean isNotEmpty(Object value) {
      if (value == null) {
        return false;
      }
      if (value instanceof String string) {
        return !string.isEmpty();
      }
      if (value instanceof Iterable<?> iterable) {
        return !Iterables.isEmpty(iterable);
      }
      if (value instanceof Map<?, ?> map) {
        return !map.isEmpty();
      }
      return true;
    }

  }

}
