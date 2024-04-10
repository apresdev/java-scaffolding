package dev.apres.scaffolding.sort;

import java.util.List;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.test.BaseTest;

class SortableTest extends BaseTest {

  @ParameterizedTest
  @MethodSource("beforeTestCases")
  void testBefore(int[] other, int expected) throws Exception {
    Truth.assertThat(Sortable.before(other)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("afterTestCases")
  void testAfter(int[] other, int expected) throws Exception {
    Truth.assertThat(Sortable.after(other)).isEqualTo(expected);
  }

  @Test
  void testSort() throws Exception {
    Sortable sortable1 = () -> 1;
    Sortable sortable2 = () -> 2;
    Sortable sortable3 = () -> 3;
    Truth.assertThat(Sortable.sort(List.of(sortable2, sortable3, sortable1)))
        .containsExactly(sortable1, sortable2, sortable3)
        .inOrder();
  }

  private static Stream<Arguments> beforeTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(new int[] { 1, 2, 3 }, 0))
        .add(Arguments.of(new int[] { -1, -2, -3 }, -4))
        .add(Arguments.of(new int[] { -100, 0, 100 }, -101))
        .add(Arguments.of(new int[] { 1, 2, Integer.MIN_VALUE }, Integer.MIN_VALUE))
        .build();
  }

  private static Stream<Arguments> afterTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(new int[] { 1, 2, 3 }, 4))
        .add(Arguments.of(new int[] { -1, -2, -3 }, 0))
        .add(Arguments.of(new int[] { -100, 0, 100 }, 101))
        .add(Arguments.of(new int[] { 1, 2, Integer.MAX_VALUE }, Integer.MAX_VALUE))
        .build();
  }

}
