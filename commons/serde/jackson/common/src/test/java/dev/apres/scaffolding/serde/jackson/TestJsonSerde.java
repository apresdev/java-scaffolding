package dev.apres.scaffolding.serde.jackson;

public interface TestJsonSerde extends TestJacksonSerde {

  @Override
  default String string() {
    return "\"string\"";
  }

  @Override
  default String emptyString() {
    return "\"\"";
  }

  @Override
  default String number() {
    return "123";
  }

  @Override
  default String real() {
    return "1.23";
  }

  @Override
  default String bigInteger() {
    return "18446744073709551614";
  }

  @Override
  default String bool() {
    return "true";
  }

  @Override
  default String enumeration() {
    return "\"ABC\"";
  }

  @Override
  default String date() {
    return "\"2009-02-13T23:31:30.123Z\"";
  }

  @Override
  default String dates() {
    return """
           {"UTC":"2009-02-13T23:31:30.123Z","EST":"2009-02-13T23:31:30.123Z"}\
           """;
  }

  @Override
  default String rfc1123Date() {
    return "\"Fri, 13 Feb 2009 23:31:30 GMT\"";
  }

  @Override
  default String dateInZone() {
    return "\"2009-02-13T18:31:30.123-05:00\"";
  }

  @Override
  default String localDate() {
    return "\"2009-02-13T23:31:30.123\"";
  }

  @Override
  default String optional() {
    return "\"value\"";
  }

  @Override
  default String list() {
    return """
           ["abc","def","xyz"]\
           """;
  }

  @Override
  default String emptyList() {
    return "[]";
  }

  @Override
  default String listWithEmptyString() {
    return """
           ["abc","","xyz"]\
           """;
  }

  @Override
  default String map() {
    return """
           {"k1":"v1","k2":"v2"}\
           """;
  }

  @Override
  default String emptyMap() {
    return "{}";
  }

  @Override
  default String mapWithEmptyValues() {
    return """
           {"k":"v"}\
           """;
  }

  @Override
  default String mapWithEmptyValuesIncluded() {
    return """
           {\
           "k":"v",\
           "emptyString":"",\
           "emptyList":[],\
           "emptyMap":{}\
           }\
           """;
  }

  @Override
  default String mapWithNullOrEmptyValuesIncluded() {
    return """
           {\
           "k":"v",\
           "emptyString":"",\
           "nullValue":null,\
           "emptyList":[],\
           "emptyMap":{}\
           }\
           """;
  }

  @Override
  default String mapWithKeyDates() {
    return """
           {"Fri, 13 Feb 2009 23:31:30 GMT":"now"}\
           """;
  }

  @Override
  default String pojo() {
    return """
           {"str":"str1","num":123,"date":"2009-02-13T23:31:30.123Z"}\
           """;
  }

  @Override
  default String mapOfPojos() {
    return """
           {\
           "pojo1":{"str":"str1","num":123,"date":"2009-02-13T23:31:30.123Z"},\
           "pojo2":{"str":"str2","num":456,"date":"2009-02-14T00:31:30.123Z"}\
           }\
           """;
  }

  @Override
  default String listOfPojos() {
    return """
           [\
           {"str":"str1","num":123,"date":"2009-02-13T23:31:30.123Z"},\
           {"str":"str2","num":456,"date":"2009-02-14T00:31:30.123Z"}\
           ]\
           """;
  }

  @Override
  default String genericType() {
    return """
           {"value":{"str":"str1","num":123,"date":"2009-02-13T23:31:30.123Z"}}\
           """;
  }

  @Override
  default String polymorphicMap() {
    return """
           {\
           "type1":{"@type":"type1","str":"value1"},\
           "type2":{"@type":"type2","str":"value2"}\
           }\
           """;
  }

  @Override
  default String polymorphicWithoutType() {
    return """
           {"type1":{"str":"value1"}}\
           """;
  }

  @Override
  default String polymorphicMapWithoutBinding() {
    return """
           {\
           "type1":{"@type":"dev.apres.scaffolding.serde.jackson.MyContractWithoutBindingImpl1","str":"value1"},\
           "type2":{"@type":"dev.apres.scaffolding.serde.jackson.MyContractWithoutBindingImpl2","str":"value2"}\
           }\
           """;
  }

  @Override
  default String pretty() {
    return """
           {
             "string" : "str",
             "num" : 123,
             "list" : [ "a", "b", "c" ],
             "obj" : {
               "k1" : "v1",
               "k2" : [ 1, 2, 3 ]
             }
           }\
           """;
  }

  @Override
  default String badInput() {
    return "{ bad JSON }";
  }

  @Override
  default String badInputMessage() {
    return "Unexpected character ('b' (code 98)): was expecting double-quote to start field name at line: 1, column: 3";
  }

}
