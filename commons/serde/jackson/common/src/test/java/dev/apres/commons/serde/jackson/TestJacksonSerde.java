package dev.apres.scaffolding.serde.jackson;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.exception.ParameterizedExceptionSubject;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.serde.Deserializer.ByteSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.MyContract;
import dev.apres.scaffolding.serde.MyImmutable;
import dev.apres.scaffolding.serde.MyPojo;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.TestSerde;
import dev.apres.scaffolding.type.TypeWrapper;

public interface TestJacksonSerde extends TestSerde, TestJacksonSerdeSupport {

  String badInputMessage();

  default String badStreamError() {
    return "i/o error in stream";
  }

  @Override
  default MyImmutable immutablePojo() {
    return _MyJacksonImmutable.builder()
        .str("str1")
        .num(123)
        .date(MOCK_ZDT)
        .build();
  }

  @Override
  default Class<?> immutableBaseClass() {
    return MyJacksonImmutable.class;
  }

  @Override
  default Class<?> immutableImplClass() {
    return _MyJacksonImmutable.class;
  }

  @Override
  default Class<?> polymorphicContract() {
    return MyJacksonContract.class;
  }

  @Override
  default MyContract polymorphicType1() {
    return new MyContractImpl1("value1");
  }

  @Override
  default MyContract polymorphicType2() {
    return new MyContractImpl2("value2");
  }

  @Override
  default Class<?> polymorphicContractWithoutBinding() {
    return MyContractWithoutBinding.class;
  }

  @Override
  default MyContract polymorphicTypeWithoutBinding1() {
    return new MyContractWithoutBindingImpl1("value1");
  }

  @Override
  default MyContract polymorphicTypeWithoutBinding2() {
    return new MyContractWithoutBindingImpl2("value2");
  }

  @Test
  default void testDeserializeBadStringInputException() throws Exception {
    SerdeException ex = Assertions.assertThrows(SerdeException.class, () -> serde().deserialize(new StringSerializedInput(badInput())));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error deserializing " + badInput());
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo(badInputMessage());
  }

  @Test
  default void testDeserializeBadBytesInputException() throws Exception {
    SerdeException ex = Assertions.assertThrows(
        SerdeException.class,
        () -> serde().deserialize(new ByteSerializedInput(badInput().getBytes(Defaults.DEFAULT_CHARSET)))
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error deserializing array of bytes of length " + badInput().length());
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo(badInputMessage());
  }

  @Test
  default void testDeserializeBadStreamInputException() throws Exception {
    SerdeException ex = Assertions.assertThrows(
        SerdeException.class,
        () -> serde().deserialize(new StreamSerializedInput(IoSuppliers.from(inputStream(badInput().getBytes(Defaults.DEFAULT_CHARSET)))))
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error deserializing test serde input stream");
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo(badInputMessage());
  }

  @Test
  default void testDeserializeBadStreamException() throws Exception {
    SerdeException ex = Assertions.assertThrows(
        SerdeException.class,
        () -> serde().deserialize(new StreamSerializedInput(IoSuppliers.from(new InputStream() {
          @Override
          public int read() throws IOException {
            throw new IOException("i/o error in stream");
          }
        })))
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .startsWith("Error deserializing dev.apres.scaffolding.serde.jackson.TestJacksonSerde$1@");
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo(badStreamError());
  }

  @Test
  default void testDeserializeToInterface() throws Exception {
    SerdeException ex = Assertions.assertThrows(
        SerdeException.class,
        () -> serde().deserialize(new StringSerializedInput(string()), MyContract.class)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error deserializing " + string());
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo("Cannot construct instance of `dev.apres.scaffolding.serde.MyContract` (no Creators, like default constructor, exist): "
                   + "abstract types either need to be mapped to concrete types, have custom deserializer, or contain additional type information");
  }

  @Test
  default void testDeserializeToBadType() throws Exception {
    SerdeException ex = Assertions.assertThrows(
        SerdeException.class,
        () -> serde().deserialize(new StringSerializedInput(string()), MyPojo.class)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error deserializing " + string());
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo("Cannot construct instance of `dev.apres.scaffolding.serde.MyPojo` (although at least one Creator exists): "
                   + "no String-argument constructor/factory method to deserialize from String value ('string')");
  }

  @Test
  default void testSerializeBadStreamException() throws Exception {
    SerdeException ex = Assertions.assertThrows(
        SerdeException.class,
        () -> serde().serialize("string").writeTo(IoSuppliers.from(new OutputStream() {
          @Override
          public void write(int b) throws IOException {
            throw new IOException("i/o error in stream");
          }
        }))
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .startsWith("Error serializing string");
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo("i/o error in stream");
  }

  @Test
  default void testSerializeWithBadTypeException() throws Exception {
    SerdeException ex = Assertions.assertThrows(
        SerdeException.class,
        () -> serde().serialize("string", SerializationContext.of(TypeWrapper.of(List.class, String.class)))
            .writeTo(IoSuppliers.from(new ByteArrayOutputStream()))
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .startsWith("Error serializing string");
    ParameterizedExceptionSubject.assertThat(ex)
        .hasUserMessageThat()
        .isEqualTo("Incompatible types: declared root type ([collection type; class java.util.List, "
                   + "contains [simple type, class java.lang.String]]) vs `java.lang.String`");
  }

}
