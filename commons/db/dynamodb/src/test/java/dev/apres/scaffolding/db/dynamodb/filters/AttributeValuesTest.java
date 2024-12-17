package dev.apres.scaffolding.db.dynamodb.filters;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.com.google.common.collect.Maps;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class AttributeValuesTest extends BaseTest implements TestUtilities {

  @Nested
  class Contains {

    @Test
    void testTopLevel() {

      final var foo = AttributeValue.builder().s("foo").build();
      final var bar = AttributeValue.builder().s("bar").build();
      final var baz = AttributeValue.builder().s("baz").build();

      final Map<String, AttributeValue> input = Maps.newHashMap();

      input.put("foo", foo);
      input.put("bar", bar);
      input.put("baz", baz);

      final var output = AttributeValues.contains("foo", input);

      Truth.assertThat(output).isTrue();

    }

    @Test
    void testMissing() {

      final var foo = AttributeValue.builder().s("foo").build();
      final var bar = AttributeValue.builder().s("bar").build();
      final var baz = AttributeValue.builder().s("baz").build();

      final Map<String, AttributeValue> input = Maps.newHashMap();

      input.put("foo", foo);
      input.put("bar", bar);
      input.put("baz", baz);

      final var output = AttributeValues.contains("bat", input);

      Truth.assertThat(output).isFalse();

    }

    @Test
    void testNested() {

      final var input = Map.of(
          "foo", AttributeValue.builder().m(Map.of(
              "bar", AttributeValue.builder().m(Map.of(
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.contains("foo.bar", input);

      Truth.assertThat(output).isTrue();

    }

    @Test
    void testWildcardProperty() {

      final var input = Map.of(
          "foo", AttributeValue.builder().m(Map.of(
              "test-1", AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build()
              )).build(),
              "test-2", AttributeValue.builder().m(Map.of(
                  "baz", AttributeValue.builder().s("baz").build()
              )).build(),
              "test-3", AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.contains("foo.*.baz", input);

      Truth.assertThat(output).isTrue();

    }

    @Test
    void testListProperty() {

      final var input = Map.of(
          "foo", AttributeValue.builder().l(List.of(
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "baz", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.contains("foo.1", input);

      Truth.assertThat(output).isTrue();

    }

    @Test
    void testList() {

      final var input = Map.of(
          "foo", AttributeValue.fromL(
              List.of(
                  AttributeValue.fromS("a"),
                  AttributeValue.fromS("b"),
                  AttributeValue.fromS("c")
              )
          )
      );

      Truth.assertThat(AttributeValues.contains("foo.0", input)).isTrue();
      Truth.assertThat(AttributeValues.contains("foo.1", input)).isTrue();
      Truth.assertThat(AttributeValues.contains("foo.2", input)).isTrue();
      Truth.assertThat(AttributeValues.contains("foo.3", input)).isFalse();

    }

    @Test
    void testNumberSet() {

      final var input = Map.of(
          "foo", AttributeValue.fromNs(
              List.of(
                  "1",
                  "2",
                  "3"
              )
          )
      );

      Truth.assertThat(AttributeValues.contains("foo.0", input)).isTrue();
      Truth.assertThat(AttributeValues.contains("foo.1", input)).isTrue();
      Truth.assertThat(AttributeValues.contains("foo.2", input)).isTrue();
      Truth.assertThat(AttributeValues.contains("foo.3", input)).isFalse();

    }

    @Test
    void testListNested() {

      final var input = Map.of(
          "foo", AttributeValue.builder().l(List.of(
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      Truth.assertThat(AttributeValues.contains("foo.1.baz", input)).isTrue();
      Truth.assertThat(AttributeValues.contains("foo.1.bat", input)).isFalse();
      Truth.assertThat(AttributeValues.contains("foo.4.baz", input)).isFalse();
    }

    @Test
    void testNumberSetNested() {
      final var input = Map.of(
          "foo", AttributeValue.builder().ns("bar", "baz", "bat").build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.contains("foo.1.1", input);
      Truth.assertThat(output).isFalse();

    }

    @Test
    void testStringNested() {
      final var input = Map.of(
          "foo", AttributeValue.builder().s("bar").build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.contains("foo.1", input);

      // This should do nothing.
      Truth.assertThat(output).isFalse();

    }

  }

  @Nested
  class Redact {

    @Test
    void testTopLevel() {

      final var foo = AttributeValue.builder().s("foo").build();
      final var bar = AttributeValue.builder().s("bar").build();
      final var baz = AttributeValue.builder().s("baz").build();

      final Map<String, AttributeValue> input = Maps.newHashMap();

      input.put("foo", foo);
      input.put("bar", bar);
      input.put("baz", baz);

      final var output = AttributeValues.redact("foo", input);

      Truth.assertThat(output).containsExactlyEntriesIn(
          Map.of(
              "bar", bar,
              "baz", baz
          )
      );

    }

    @Test
    void testMissing() {

      final var foo = AttributeValue.builder().s("foo").build();
      final var bar = AttributeValue.builder().s("bar").build();
      final var baz = AttributeValue.builder().s("baz").build();

      final Map<String, AttributeValue> input = Maps.newHashMap();

      input.put("foo", foo);
      input.put("bar", bar);
      input.put("baz", baz);

      final var output = AttributeValues.redact("bat", input);

      Truth.assertThat(output).isEqualTo(input);

    }

    @Test
    void testNested() {

      final var input = Map.of(
          "foo", AttributeValue.builder().m(Map.of(
              "bar", AttributeValue.builder().m(Map.of(
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.redact("foo.bar", input);

      Truth.assertThat(output).containsExactlyEntriesIn(
          Map.of(
              "foo", AttributeValue.builder().m(Map.of()).build(),
              "bat", AttributeValue.builder().s("bat").build()
          )
      );

    }

    @Test
    void testWildcardProperty() {

      final var input = Map.of(
          "foo", AttributeValue.builder().m(Map.of(
              "test-1", AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build()
              )).build(),
              "test-2", AttributeValue.builder().m(Map.of(
                  "baz", AttributeValue.builder().s("baz").build()
              )).build(),
              "test-3", AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.redact("foo.*.baz", input);

      Truth.assertThat(output).containsExactlyEntriesIn(
          Map.of(
              "foo", AttributeValue.builder().m(Map.of(
                  "test-1", AttributeValue.builder().m(Map.of(
                      "bar", AttributeValue.builder().s("baz").build()
                  )).build(),
                  "test-2", AttributeValue.builder().m(Map.of(
                  )).build(),
                  "test-3", AttributeValue.builder().m(Map.of(
                      "bar", AttributeValue.builder().s("baz").build()
                  )).build()
              )).build(),
              "bat", AttributeValue.builder().s("bat").build()
          )
      );

    }

    @Test
    void testListProperty() {

      final var input = Map.of(
          "foo", AttributeValue.builder().l(List.of(
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "baz", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.redact("foo.1", input);

      Truth.assertThat(output).containsExactlyEntriesIn(
          Map.of(
              "foo", AttributeValue.builder().l(List.of(
                  AttributeValue.builder().m(Map.of(
                      "bar", AttributeValue.builder().s("baz").build()
                  )).build(),
                  AttributeValue.builder().m(Map.of(
                      "bar", AttributeValue.builder().s("baz").build(),
                      "baz", AttributeValue.builder().s("baz").build()
                  )).build()
              )).build(),
              "bat", AttributeValue.builder().s("bat").build()
          )
      );

    }

    @Test
    void testListNested() {

      final var input = Map.of(
          "foo", AttributeValue.builder().l(List.of(
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build(),
              AttributeValue.builder().m(Map.of(
                  "bar", AttributeValue.builder().s("baz").build(),
                  "baz", AttributeValue.builder().s("baz").build()
              )).build()
          )).build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.redact("foo.1.baz", input);

      Truth.assertThat(output).containsExactlyEntriesIn(
          Map.of(
              "foo", AttributeValue.builder().l(List.of(
                  AttributeValue.builder().m(Map.of(
                      "bar", AttributeValue.builder().s("baz").build()
                  )).build(),
                  AttributeValue.builder().m(Map.of(
                      "bar", AttributeValue.builder().s("baz").build()
                  )).build(),
                  AttributeValue.builder().m(Map.of(
                      "bar", AttributeValue.builder().s("baz").build(),
                      "baz", AttributeValue.builder().s("baz").build()
                  )).build()
              )).build(),
              "bat", AttributeValue.builder().s("bat").build()
          )
      );

    }

    @Test
    void testNumberSet() {

      final var input = Map.of(
          "foo", AttributeValue.builder().ns("bar", "baz", "bat").build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.redact("foo.1", input);

      Truth.assertThat(output).containsExactlyEntriesIn(
          Map.of(
              "foo", AttributeValue.builder().ns("bar", "bat").build(),
              "bat", AttributeValue.builder().s("bat").build()
          )
      );

    }

    @Test
    void testNumberSetNested() {
      final var input = Map.of(
          "foo", AttributeValue.builder().ns("bar", "baz", "bat").build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.redact("foo.1.1", input);
      Truth.assertThat(output).isEqualTo(input);

    }

    @Test
    void testStringNested() {
      final var input = Map.of(
          "foo", AttributeValue.builder().s("bar").build(),
          "bat", AttributeValue.builder().s("bat").build()
      );

      final var output = AttributeValues.redact("foo.1", input);

      // This should do nothing.
      Truth.assertThat(output).isEqualTo(input);

    }

  }

}
