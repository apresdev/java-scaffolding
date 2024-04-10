package dev.apres.scaffolding.range;

import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.range.Range.Inclusion;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;
import dev.apres.scaffolding.type.TypeException;

class ComparableRangeTest extends BaseTest implements TestModelObject<ComparableRange<String>> {

  private static final ComparableRange<String> EXCLUSIVE = new ComparableRange<>("a", "d");
  private static final ComparableRange<String> INCLUSIVE = new ComparableRange<>("a", "d", EnumFlags.of(Inclusion.LOWER, Inclusion.UPPER));
  private static final ComparableRange<String> LOWER_INCLUSIVE = new ComparableRange<>("a", "d", EnumFlags.of(Inclusion.LOWER));
  private static final ComparableRange<String> UPPER_INCLUSIVE = new ComparableRange<>("a", "d", EnumFlags.of(Inclusion.UPPER));

  @Override
  public InstanceWrapper<ComparableRange<String>> instances() {
    return new InstanceWrapper<>(
        () -> new ComparableRange<>("a", "d", EnumFlags.empty()),
        new ComparableRange<>("a", "d", EnumFlags.of(Inclusion.LOWER, Inclusion.UPPER))
    );
  }

  @Override
  public boolean skipEqualsVerifier() {
    return true;
  }

  @Test
  void testInvalidRange() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new ComparableRange<>("b", "a"));
  }

  @ParameterizedTest
  @MethodSource("contains")
  void testContains(Range<? super String> range, String value, boolean expected) throws Exception {
    Truth.assertThat(range.contains(value)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("stringValue")
  void testToString(Range<? super String> range, String value) throws Exception {
    Truth.assertThat(range.toString()).isEqualTo(value);
  }

  private static Stream<Arguments> contains() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(EXCLUSIVE, "a", false))
        .add(Arguments.of(EXCLUSIVE, "b", true))
        .add(Arguments.of(EXCLUSIVE, "c", true))
        .add(Arguments.of(EXCLUSIVE, "d", false))

        .add(Arguments.of(INCLUSIVE, "Z", false))
        .add(Arguments.of(INCLUSIVE, "a", true))
        .add(Arguments.of(INCLUSIVE, "b", true))
        .add(Arguments.of(INCLUSIVE, "c", true))
        .add(Arguments.of(INCLUSIVE, "d", true))
        .add(Arguments.of(INCLUSIVE, "e", false))

        .add(Arguments.of(LOWER_INCLUSIVE, "a", true))
        .add(Arguments.of(LOWER_INCLUSIVE, "b", true))
        .add(Arguments.of(LOWER_INCLUSIVE, "c", true))
        .add(Arguments.of(LOWER_INCLUSIVE, "d", false))

        .add(Arguments.of(UPPER_INCLUSIVE, "a", false))
        .add(Arguments.of(UPPER_INCLUSIVE, "b", true))
        .add(Arguments.of(UPPER_INCLUSIVE, "c", true))
        .add(Arguments.of(UPPER_INCLUSIVE, "d", true))
        .build();
  }

  private static Stream<Arguments> stringValue() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(EXCLUSIVE, "]a, d["))
        .add(Arguments.of(INCLUSIVE, "[a, d]"))
        .add(Arguments.of(LOWER_INCLUSIVE, "[a, d["))
        .add(Arguments.of(UPPER_INCLUSIVE, "]a, d]"))
        .build();
  }

}
