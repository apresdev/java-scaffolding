package dev.apres.scaffolding.serde.jackson.yaml;

import java.util.List;
import javax.inject.Singleton;

import dagger.Component;
import org.junit.jupiter.api.BeforeEach;

import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.TestJacksonSerde;
import dev.apres.scaffolding.test.BaseTest;

class YamlSerdeTest extends BaseTest implements TestJacksonSerde {

  private Serde yaml;

  @BeforeEach
  void beforeEach() throws Exception {
    yaml = DaggerYamlSerdeTest_YamlComponent.create().yamlSerde();
  }

  @Override
  public Serde serde() {
    return yaml;
  }

  @Override
  public String string() {
    return """
           --- "string"
           """;
  }

  @Override
  public String emptyString() {
    return """
           --- ""
           """;
  }

  @Override
  public String number() {
    return """
           --- 123
           """;
  }

  @Override
  public String real() {
    return """
           --- 1.23
           """;
  }

  @Override
  public String bigInteger() {
    return """
           --- 18446744073709551614
           """;
  }

  @Override
  public String bool() {
    return """
           --- true
           """;
  }

  @Override
  public String enumeration() {
    return """
           --- "ABC"
           """;
  }

  @Override
  public String date() {
    return """
           --- "2009-02-13T23:31:30.123Z"
           """;
  }

  @Override
  public String dates() {
    return """
           ---
           UTC: "2009-02-13T23:31:30.123Z"
           EST: "2009-02-13T23:31:30.123Z"
           """;
  }

  @Override
  public String rfc1123Date() {
    return """
           --- "Fri, 13 Feb 2009 23:31:30 GMT"
           """;
  }

  @Override
  public String dateInZone() {
    return """
           --- "2009-02-13T18:31:30.123-05:00"
           """;
  }

  @Override
  public String localDate() {
    return """
           --- "2009-02-13T23:31:30.123"
           """;
  }

  @Override
  public String optional() {
    return """
           --- "value"
           """;
  }

  @Override
  public String list() {
    return """
           ---
           - "abc"
           - "def"
           - "xyz"
           """;
  }

  @Override
  public String emptyList() {
    return """
           --- []
           """;
  }

  @Override
  public String listWithEmptyString() {
    return """
           ---
           - "abc"
           - ""
           - "xyz"
           """;
  }

  @Override
  public String map() {
    return """
           ---
           k1: "v1"
           k2: "v2"
           """;
  }

  @Override
  public String emptyMap() {
    return """
           --- {}
           """;
  }

  @Override
  public String mapWithEmptyValues() {
    return """
           ---
           k: "v"
           """;
  }

  @Override
  public String mapWithEmptyValuesIncluded() {
    return """
           ---
           k: "v"
           emptyString: ""
           emptyList: []
           emptyMap: {}
           """;
  }

  @Override
  public String mapWithNullOrEmptyValuesIncluded() {
    return """
           ---
           k: "v"
           emptyString: ""
           nullValue: null
           emptyList: []
           emptyMap: {}
           """;
  }

  @Override
  public String mapWithKeyDates() {
    return """
           ---
           Fri, 13 Feb 2009 23:31:30 GMT: "now"
           """;
  }

  @Override
  public String pojo() {
    return """
           ---
           str: "str1"
           num: 123
           date: "2009-02-13T23:31:30.123Z"
           """;
  }

  @Override
  public String mapOfPojos() {
    return """
           ---
           pojo1:
             str: "str1"
             num: 123
             date: "2009-02-13T23:31:30.123Z"
           pojo2:
             str: "str2"
             num: 456
             date: "2009-02-14T00:31:30.123Z"
           """;
  }

  @Override
  public String listOfPojos() {
    return """
           ---
           - str: "str1"
             num: 123
             date: "2009-02-13T23:31:30.123Z"
           - str: "str2"
             num: 456
             date: "2009-02-14T00:31:30.123Z"
           """;
  }

  @Override
  public String genericType() {
    return """
           ---
           value:
             str: "str1"
             num: 123
             date: "2009-02-13T23:31:30.123Z"
           """;
  }

  @Override
  public String polymorphicMap() {
    return """
           ---
           type1: !<type1>
             str: "value1"
           type2: !<type2>
             str: "value2"
           """;
  }

  @Override
  public String polymorphicWithoutType() {
    return """
           ---
           type1:
             str: "value1"
           """;
  }

  @Override
  public String polymorphicMapWithoutBinding() {
    return """
           ---
           type1: !<dev.apres.scaffolding.serde.jackson.MyContractWithoutBindingImpl1>
             str: "value1"
           type2: !<dev.apres.scaffolding.serde.jackson.MyContractWithoutBindingImpl2>
             str: "value2"
           """;
  }

  @Override
  public String pretty() {
    return """
           ---
           string: str
           num: 123
           list:
           - a
           - b
           - c
           obj:
             k1: v1
             k2:
             - 1
             - 2
             - 3
           """;
  }

  @Override
  public String badInput() {
    return """
           ---
           k1: v2
            k2: v2
           """;
  }

  @Override
  public String badInputMessage() {
    return """
           mapping values are not allowed here
            in 'reader', line 3, column 4:
                k2: v2
                  ^
            at line: 3, column: 4\
           """;
  }

  @Override
  public String badStreamError() {
    return "i/o error in stream at line: 1, column: 1";
  }

  @Override
  public Iterable<String> supportedStrings() {
    return List.of("--- YAML string");
  }

  @Override
  public String unsupportedString() {
    return "not YAML";
  }

  @Singleton
  @Component(
      modules = TestYamlModule.class
  )
  public interface YamlComponent extends TestYamlComponent {}

}
