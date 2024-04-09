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

class NumberRangeTest extends BaseTest implements TestModelObject<NumberRange> {

  private static final NumberRange EXCLUSIVE = new NumberRange(1, 4);
  private static final NumberRange INCLUSIVE = new NumberRange(1, 4, EnumFlags.of(Inclusion.LOWER, Inclusion.UPPER));
  private static final NumberRange LOWER_INCLUSIVE = new NumberRange(1, 4, EnumFlags.of(Inclusion.LOWER));
  private static final NumberRange UPPER_INCLUSIVE = new NumberRange(1, 4, EnumFlags.of(Inclusion.UPPER));

  @Override
  public InstanceWrapper<NumberRange> instances() {
    return new InstanceWrapper<>(
        () -> new NumberRange(1, 4, EnumFlags.empty()),
        new NumberRange(1, 4, EnumFlags.of(Inclusion.LOWER, Inclusion.UPPER))
    );
  }

  @Override
  public boolean skipEqualsVerifier() {
    return true;
  }

  @Test
  void testInvalidRange() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new NumberRange(2, 1));
  }

  @ParameterizedTest
  @MethodSource("contains")
  void testContains(Range<Number> range, Number value, boolean expected) throws Exception {
    Truth.assertThat(range.contains(value)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("stringValue")
  void testToString(NumberRange range, String value) throws Exception {
    Truth.assertThat(range.toString()).isEqualTo(value);
  }

  private static Stream<Arguments> contains() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(EXCLUSIVE, 1, false))
        .add(Arguments.of(EXCLUSIVE, 2, true))
        .add(Arguments.of(EXCLUSIVE, 3, true))
        .add(Arguments.of(EXCLUSIVE, 4, false))
        .add(Arguments.of(EXCLUSIVE, 5, false))

        .add(Arguments.of(INCLUSIVE, 0, false))
        .add(Arguments.of(INCLUSIVE, 1, true))
        .add(Arguments.of(INCLUSIVE, 2, true))
        .add(Arguments.of(INCLUSIVE, 3, true))
        .add(Arguments.of(INCLUSIVE, 4, true))
        .add(Arguments.of(INCLUSIVE, 5, false))

        .add(Arguments.of(LOWER_INCLUSIVE, 1, true))
        .add(Arguments.of(LOWER_INCLUSIVE, 2, true))
        .add(Arguments.of(LOWER_INCLUSIVE, 3, true))
        .add(Arguments.of(LOWER_INCLUSIVE, 4, false))

        .add(Arguments.of(UPPER_INCLUSIVE, 1, false))
        .add(Arguments.of(UPPER_INCLUSIVE, 2, true))
        .add(Arguments.of(UPPER_INCLUSIVE, 3, true))
        .add(Arguments.of(UPPER_INCLUSIVE, 4, true))
        .build();
  }

  private static Stream<Arguments> stringValue() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(EXCLUSIVE, "]1, 4["))
        .add(Arguments.of(INCLUSIVE, "[1, 4]"))
        .add(Arguments.of(LOWER_INCLUSIVE, "[1, 4["))
        .add(Arguments.of(UPPER_INCLUSIVE, "]1, 4]"))
        .build();
  }

}
