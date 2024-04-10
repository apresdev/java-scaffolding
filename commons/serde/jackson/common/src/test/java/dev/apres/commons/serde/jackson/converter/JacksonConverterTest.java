package dev.apres.scaffolding.serde.jackson.converter;

import java.util.Map;
import javax.inject.Singleton;

import com.google.common.truth.Truth;
import dagger.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.MyContract;
import dev.apres.scaffolding.serde.MyImmutable;
import dev.apres.scaffolding.serde.MyPojo;
import dev.apres.scaffolding.serde.MyRecord;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonSerdeTestModule;
import dev.apres.scaffolding.serde.jackson.MyContractImpl1;
import dev.apres.scaffolding.serde.jackson.MyJacksonContract;
import dev.apres.scaffolding.serde.jackson.MyJacksonImmutable;
import dev.apres.scaffolding.serde.jackson._MyJacksonImmutable;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.TypeWrapper;

class JacksonConverterTest extends BaseTest implements TestDates, TestWithJacksonPolymorphism {

  private static final Map<String, Object> DATA = Map.of(
      "str", "value",
      "num", 12,
      "date", MOCK_DATE
  );
  private Converter converter;
  private MyRecord myRecord;
  private MyPojo myPojo;
  private MyImmutable myImmutable;

  @BeforeEach
  void beforeEach() throws Exception {
    converter = DaggerJacksonConverterTest_JacksonComponent.create().converter();

    myRecord = new MyRecord("value", 12, MOCK_ZDT);

    myPojo = new MyPojo();
    myPojo.setStr("value");
    myPojo.setNum(12);
    myPojo.setDate(MOCK_ZDT);

    myImmutable = _MyJacksonImmutable.builder()
        .str("value")
        .num(12)
        .date(MOCK_ZDT)
        .build();
  }

  @Test
  void testConvertToRecord() throws Exception {
    MyRecord converted = converter.convert(DATA, TypeWrapper.of(MyRecord.class));
    Truth.assertThat(converted).isEqualTo(myRecord);
    Map<String, Object> map = converter.convert(converted, TypeWrapper.of(Map.class, String.class, Object.class));
    Truth.assertThat(map).containsExactlyEntriesIn(DATA);
  }

  @Test
  void testConvertToPojo() throws Exception {
    MyPojo converted = converter.convert(DATA, TypeWrapper.of(MyPojo.class));
    Truth.assertThat(converted).isEqualTo(myPojo);
    Map<String, Object> map = converter.convert(converted, TypeWrapper.of(Map.class, String.class, Object.class));
    Truth.assertThat(map).containsExactlyEntriesIn(DATA);
  }

  @Test
  void testConvertToImmutable() throws Exception {
    MyImmutable converted = converter.convert(DATA, TypeWrapper.of(MyJacksonImmutable.class));
    Truth.assertThat(converted).isEqualTo(myImmutable);
    Map<String, Object> map = converter.convert(converted, TypeWrapper.of(Map.class, String.class, Object.class));
    Truth.assertThat(map).containsExactlyEntriesIn(DATA);
  }

  @Test
  void testConvertRecordToPojo() throws Exception {
    MyPojo converted = converter.convert(myRecord, TypeWrapper.of(MyPojo.class));
    Truth.assertThat(converted).isEqualTo(myPojo);
    Truth.assertThat((MyRecord) converter.convert(converted, TypeWrapper.of(MyRecord.class))).isEqualTo(myRecord);
  }

  @Test
  void testConvertPolymorphicType() throws Exception {
    Map<String, Object> data = Map.of(
        "@type", "type1",
        "str", "value"
    );
    MyContract converted = converter.convert(data, TypeWrapper.of(MyJacksonContract.class));
    Truth.assertThat(converted).isEqualTo(new MyContractImpl1("value"));
    Map<String, Object> map = converter.convert(converted, TypeWrapper.of(Map.class, String.class, Object.class));
    Truth.assertThat(map).containsExactlyEntriesIn(data);
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          JacksonSerdeTestModule.class,
          JacksonConverterModule.class,
          DatesModule.class
      }
  )
  interface JacksonComponent {

    Converter converter();

  }

}
