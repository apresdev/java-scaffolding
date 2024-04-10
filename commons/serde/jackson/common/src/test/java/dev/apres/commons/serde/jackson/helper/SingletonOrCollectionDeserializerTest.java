package dev.apres.scaffolding.serde.jackson.helper;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;
import dev.apres.scaffolding.type.TypeWrapper;

@SuppressWarnings("unchecked")
class SingletonOrCollectionDeserializerTest extends BaseTest implements TestUtilities {

  private ObjectMapper mapper;

  @BeforeEach
  void beforeEach() throws Exception {
    mapper = new ObjectMapper();
  }

  @Test
  void testDeserializeCommaString() throws Exception {
    Data data = mapper.readerFor(Data.class).readValue("""
                                                       { "commaStrings": "a,b,c" }
                                                       """);
    Truth.assertThat(data.getCommaStrings()).containsExactly("a", "b", "c");
  }

  @Test
  void testDeserializeString() throws Exception {
    Data data = mapper.readerFor(Data.class).readValue("""
                                                       { "strings": "a,b,c" }
                                                       """);
    Truth.assertThat(data.getStrings()).containsExactly("a,b,c");
  }

  @Test
  void testDeserializeListOfString() throws Exception {
    Data data = mapper.readerFor(Data.class).readValue("""
                                                       { "strings": ["a", "b", "c" ] }
                                                       """);
    Truth.assertThat(data.getStrings()).containsExactly("a", "b", "c");
  }

  @Test
  void testDeserializeSetOfStrings() throws Exception {
    Data data = mapper.readerFor(Data.class).readValue("""
                                                       { "setOfStrings": ["a", "b", "c", "b" ] }
                                                       """);
    Truth.assertThat(data.getSetOfStrings()).containsExactly("a", "b", "c");
  }

  @Test
  void testDeserializeStringAsSet() throws Exception {
    Data data = mapper.readerFor(Data.class).readValue("""
                                                       { "setOfStrings": "a,b,a" }
                                                       """);
    Truth.assertThat(data.getSetOfStrings()).containsExactly("a", "b");
  }

  @Test
  void testDeserializeNumbers() throws Exception {
    Data data = mapper.readerFor(Data.class).readValue("""
                                                       { "numbers": 1 }
                                                       """);
    Truth.assertThat(data.getNumbers()).containsExactly(1);
  }

  static class MyCommaDelimitedStringDeserializer extends JsonDeserializer<List<String>> {

    @Override
    public List<String> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      return SingletonOrCollectionDeserializer.deserialize(p, ctxt, List.class, TypeWrapper.of(String.class), List::of, true);
    }

  }

  static class MyStringDeserializer extends JsonDeserializer<List<String>> {

    @Override
    public List<String> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      return SingletonOrCollectionDeserializer.deserialize(p, ctxt, List.class, TypeWrapper.of(String.class), List::of, false);
    }

  }

  static class MyNumberDeserializer extends JsonDeserializer<List<Integer>> {

    @Override
    public List<Integer> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      return SingletonOrCollectionDeserializer.deserialize(p, ctxt, List.class, TypeWrapper.of(Integer.class), List::of, true);
    }

  }

  static class MyStringSetDeserializer extends JsonDeserializer<Set<String>> {

    @Override
    public Set<String> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      return SingletonOrCollectionDeserializer.deserialize(p, ctxt, Set.class, TypeWrapper.of(String.class), Set::of, true);
    }

  }

  static class Data {

    @JsonDeserialize(using = MyCommaDelimitedStringDeserializer.class)
    private List<String> commaStrings;
    @JsonDeserialize(using = MyStringDeserializer.class)
    private List<String> strings;
    @JsonDeserialize(using = MyStringSetDeserializer.class)
    private Set<String> setOfStrings;
    @JsonDeserialize(using = MyNumberDeserializer.class)
    private List<Integer> numbers;

    public List<String> getCommaStrings() {
      return commaStrings;
    }

    public void setCommaStrings(List<String> commaStrings) {
      this.commaStrings = commaStrings;
    }

    public List<String> getStrings() {
      return strings;
    }

    public void setStrings(List<String> strings) {
      this.strings = strings;
    }

    public Set<String> getSetOfStrings() {
      return setOfStrings;
    }

    public void setSetOfStrings(Set<String> setOfStrings) {
      this.setOfStrings = setOfStrings;
    }

    public List<Integer> getNumbers() {
      return numbers;
    }

    public void setNumbers(List<Integer> numbers) {
      this.numbers = numbers;
    }

  }

}
