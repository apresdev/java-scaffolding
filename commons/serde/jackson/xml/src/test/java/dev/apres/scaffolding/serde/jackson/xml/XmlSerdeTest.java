package dev.apres.scaffolding.serde.jackson.xml;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.inject.Singleton;

import dagger.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.serde.Deserializer.SerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.Serializer.SerializedOutput;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonSerdeTestModule;
import dev.apres.scaffolding.serde.jackson.TestJacksonSerde;
import dev.apres.scaffolding.serde.jackson.xml.XmlModule.Xml;
import dev.apres.scaffolding.test.BaseTest;

class XmlSerdeTest extends BaseTest implements TestJacksonSerde {

  private static final Set<String> SKIP_DESERIALIZATION = Set.of(
      "mapWithKeyDates", // doesn't like comma in key name
      "mapWithEmptyValuesIncluded", // somehow doesn't preserve the empty list
      "polymorphic", // probably requires more work to get polymorphic deserialization working with XML
      "polymorphicWithoutType",
      "polymorphicWithoutBinding"
  );

  private Serde xml;

  @BeforeEach
  void beforeEach() throws Exception {
    xml = DaggerXmlSerdeTest_XmlComponent.create().xmlSerde();
  }

  @Override
  public Serde serde() {
    return xml;
  }

  @Override
  public String string() {
    return "<String>string</String>";
  }

  @Override
  public String emptyString() {
    return "<String></String>";
  }

  @Override
  public String number() {
    return "<Integer>123</Integer>";
  }

  @Override
  public String real() {
    return "<Double>1.23</Double>";
  }

  @Override
  public String bigInteger() {
    return "<BigInteger>18446744073709551614</BigInteger>";
  }

  @Override
  public String bool() {
    return "<Boolean>true</Boolean>";
  }

  @Override
  public String enumeration() {
    return "<TestEnum>ABC</TestEnum>";
  }

  @Override
  public String date() {
    return "<ZonedDateTime>2009-02-13T23:31:30.123Z</ZonedDateTime>";
  }

  @Override
  public String dates() {
    return """
           <LinkedHashMap>\
           <UTC>2009-02-13T23:31:30.123Z</UTC>\
           <EST>2009-02-13T23:31:30.123Z</EST>\
           </LinkedHashMap>\
           """;
  }

  @Override
  public String rfc1123Date() {
    return "<ZonedDateTime>Fri, 13 Feb 2009 23:31:30 GMT</ZonedDateTime>";
  }

  @Override
  public String dateInZone() {
    return "<ZonedDateTime>2009-02-13T18:31:30.123-05:00</ZonedDateTime>";
  }

  @Override
  public String localDate() {
    return "<LocalDateTime>2009-02-13T23:31:30.123</LocalDateTime>";
  }

  @Override
  public String optional() {
    return "<Optional>value</Optional>";
  }

  @Override
  public String list() {
    return """
           <ListN>\
           <item>abc</item>\
           <item>def</item>\
           <item>xyz</item>\
           </ListN>\
           """;
  }

  @Override
  public String emptyList() {
    return "<ListN/>";
  }

  @Override
  public String listWithEmptyString() {
    return """
           <ListN>\
           <item>abc</item>\
           <item></item>\
           <item>xyz</item>\
           </ListN>\
           """;
  }

  @Override
  public String map() {
    return """
           <RegularImmutableMap>\
           <k1>v1</k1>\
           <k2>v2</k2>\
           </RegularImmutableMap>\
           """;
  }

  @Override
  public String emptyMap() {
    return "<MapN/>";
  }

  @Override
  public String mapWithEmptyValues() {
    return "<LinkedHashMap><k>v</k></LinkedHashMap>";
  }

  @Override
  public String mapWithEmptyValuesIncluded() {
    return """
           <LinkedHashMap>\
           <k>v</k>\
           <emptyString></emptyString>\
           <emptyMap/>\
           </LinkedHashMap>\
           """;
  }

  @Override
  public String mapWithNullOrEmptyValuesIncluded() {
    return """
           <LinkedHashMap>\
           <k>v</k>\
           <emptyString></emptyString>\
           <nullValue/>\
           <emptyMap/>\
           </LinkedHashMap>\
           """;
  }

  @Override
  public String mapWithKeyDates() {
    return "<Map1><Fri, 13 Feb 2009 23:31:30 GMT>now</Fri, 13 Feb 2009 23:31:30 GMT></Map1>";
  }

  @Override
  public String pojo() {
    return """
           <MyPojo>\
           <str>str1</str>\
           <num>123</num>\
           <date>2009-02-13T23:31:30.123Z</date>\
           </MyPojo>\
           """;
  }

  @Override
  public String mapOfPojos() {
    return """
           <RegularImmutableMap>\
           <pojo1>\
           <str>str1</str>\
           <num>123</num>\
           <date>2009-02-13T23:31:30.123Z</date>\
           </pojo1>\
           <pojo2>\
           <str>str2</str>\
           <num>456</num>\
           <date>2009-02-14T00:31:30.123Z</date>\
           </pojo2>\
           </RegularImmutableMap>\
           """;
  }

  @Override
  public String listOfPojos() {
    return """
           <List12>\
           <item>\
           <str>str1</str>\
           <num>123</num>\
           <date>2009-02-13T23:31:30.123Z</date>\
           </item>\
           <item>\
           <str>str2</str>\
           <num>456</num>\
           <date>2009-02-14T00:31:30.123Z</date>\
           </item>\
           </List12>\
           """;
  }

  @Override
  public String genericType() {
    return """
           <MyGenericType>\
           <value>\
           <str>str1</str>\
           <num>123</num>\
           <date>2009-02-13T23:31:30.123Z</date>\
           </value>\
           </MyGenericType>\
           """;
  }

  @Override
  public String polymorphicMap() {
    return """
           <Map>\
           <type1 @type="type1">\
           <str>value1</str>\
           </type1>\
           <type2 @type="type2">\
           <str>value2</str>\
           </type2>\
           </Map>\
           """;
  }

  @Override
  public String polymorphicWithoutType() {
    return """
           <Map1>\
           <type1>\
           <str>value1</str>\
           </type1>\
           </Map1>\
           """;
  }

  @Override
  public String polymorphicMapWithoutBinding() {
    return """
           <Map>\
           <type1 @type="dev.apres.scaffolding.serde.jackson.MyContractWithoutBindingImpl1">\
           <str>value1</str>\
           </type1>\
           <type2 @type="dev.apres.scaffolding.serde.jackson.MyContractWithoutBindingImpl2">\
           <str>value2</str>\
           </type2>\
           </Map>\
           """;
  }

  @Override
  public String pretty() {
    return """
           <RegularImmutableMap>
             <string>str</string>
             <num>123</num>
             <list>a</list>
             <list>b</list>
             <list>c</list>
             <obj>
               <k1>v1</k1>
               <k2>1</k2>
               <k2>2</k2>
               <k2>3</k2>
             </obj>
           </RegularImmutableMap>
           """;
  }

  @Override
  public String badInput() {
    return "<bad xml>";
  }

  @Override
  public String record() {
    return """
           <MyRecord>\
           <str>str1</str>\
           <num>123</num>\
           <date>2009-02-13T23:31:30.123Z</date>\
           </MyRecord>\
           """;
  }

  @Override
  public String immutable() {
    return """
           <_MyJacksonImmutable>\
           <str>str1</str>\
           <num>123</num>\
           <date>2009-02-13T23:31:30.123Z</date>\
           </_MyJacksonImmutable>\
           """;
  }

  @Override
  public String deserializeToBadTypeMessage() {
    return "Unrecognized field \"\" (class dev.apres.scaffolding.serde.MyPojo), not marked as ignorable";
  }

  @Override
  @ParameterizedTest(name = "test={0}, input={1}")
  @MethodSource("allTestCases")
  @SuppressWarnings("PMD.JUnit5TestShouldBePackagePrivate")
  public void testDeserializer(
      final String testName,
      final String input,
      final TestCase test,
      final Function<? super SerializedOutput, Object> serializedOutput,
      final Function<? super TestCase, Object> expected,
      final Supplier<? extends SerializedInput> serializedInput
  ) {
    if (!SKIP_DESERIALIZATION.contains(testName)) {
      TestJacksonSerde.super.testDeserializer(testName, input, test, serializedOutput, expected, serializedInput);
    }
  }

  @Override
  public String badInputMessage() {
    return """
           Unexpected character '>' (code 62) expected '='
            at [row,col {unknown-source}]: [1,9] at line: 1, column: 9\
           """;
  }

  @Override
  public String badStreamError() {
    return "i/o error in stream at line: 1, column: 1";
  }

  @Override
  public Iterable<String> supportedStrings() {
    return List.of("<?xml");
  }

  @Override
  public String unsupportedString() {
    return "not XML";
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          JacksonSerdeTestModule.class,
          XmlModule.class,
          DatesModule.class
      }
  )
  interface XmlComponent {

    @Xml
    Serde xmlSerde();

  }

}
