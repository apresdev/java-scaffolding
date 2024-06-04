package dev.apres.scaffolding.type.comparator;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.property.PropertyResolver;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.comparator.Context.Option;

class TypedValueComparatorTest extends BaseTest {

  @Test
  void testCompareNulls() throws Exception {
    TestComparisons.assertEqual(null, null);
  }

  @Test
  void testCompareNullWithNullPlaceholder() throws Exception {
    TestComparisons.assertEqual(null, Null.INSTANCE);
    TestComparisons.assertEqual(Null.INSTANCE, null);
  }

  @Test
  void testCompareNullPlaceholders() throws Exception {
    TestComparisons.assertEqual(Null.INSTANCE, Null.INSTANCE);
  }

  @Test
  void testCompareNullWithObject() throws Exception {
    assertDifferent(null, "abc", """
                                 Comparison errors:
                                  - .: Expecting abc, got null
                                 expected: 0
                                 but was : -1\
                                 """);
  }

  @Test
  void testCompareObjectWithNull() throws Exception {
    assertDifferent("abc", null, """
                                 Comparison errors:
                                  - .: Expecting null, got abc
                                 expected: 0
                                 but was : 1\
                                 """);
  }

  @Test
  void testCompareWithOptional() throws Exception {
    TestComparisons.assertEqual("abc", Optional.of("abc"));
  }

  @Test
  void testCompareWithEmptyOptional() throws Exception {
    assertDifferent(Optional.empty(), "abc", """
                                             Comparison errors:
                                              - .: Expecting abc, got null
                                             expected: 0
                                             but was : -1\
                                             """);
  }

  @Test
  void testCompareSame() throws Exception {
    Object obj = new Object();
    TestComparisons.assertEqual(obj, obj);
  }

  @Test
  void testCompareDifferent() throws Exception {
    Object obj1 = new Object();
    Object obj2 = new Object();
    assertDifferent(obj1, obj2, Messages.format("""
                                                Comparison errors:
                                                 - .: Expecting {}, got {}
                                                expected: 0
                                                but was : 1\
                                                """, obj2, obj1));
  }

  @Test
  void testCompareDifferentSameToString() throws Exception {
    Object obj1 = new Object() {
      @Override
      public String toString() {
        return "obj";
      }
    };
    Object obj2 = new Object() {
      @Override
      public String toString() {
        return "obj";
      }
    };
    TestComparisons.assertEqual(new Context(EnumFlags.of(Option.STRING_FALLBACK)), obj1, obj2);
  }

  @Test
  void testCompareIntAndLong() throws Exception {
    TestComparisons.assertEqual(123, 123L);
  }

  @Test
  void testCompareFloatAndDouble() throws Exception {
    TestComparisons.assertEqual(1.5f, 1.5);
  }

  @Test
  void testCompareIntAndBigInteger() throws Exception {
    TestComparisons.assertEqual(123, BigInteger.valueOf(123L));
  }

  @Test
  void testCompareDoubleAndBigDecimal() throws Exception {
    TestComparisons.assertEqual(1.23, BigDecimal.valueOf(1.23));
  }

  @Test
  void testCompareLongAndDouble() throws Exception {
    TestComparisons.assertEqual(123L, 123.0);
  }

  @Test
  void testCompareDifferentNumbers() throws Exception {
    assertDifferent(12, 45, """
                            Comparison errors:
                             - .: Expecting 45, got 12
                            expected: 0
                            but was : -1\
                            """);
  }

  @Test
  void testCompareNumberAndStringNumber() throws Exception {
    TestComparisons.assertEqual(123L, "123");
  }

  @Test
  void testCompareStrings() throws Exception {
    TestComparisons.assertEqual("abc", "abc");
  }

  @Test
  void testCompareStringsDifferentStrings() throws Exception {
    assertDifferent("abc", "def", """
                                  Comparison errors:
                                   - .: Expecting def, got abc
                                  expected: 0
                                  but was : -1\
                                  """);
  }

  @Test
  void testCompareStringsDifferentCase() throws Exception {
    assertDifferent("abc", "ABC", """
                                  Comparison errors:
                                   - .: Expecting ABC, got abc
                                  expected: 0
                                  but was : 1\
                                  """);
  }

  @Test
  void testCompareBooleans() throws Exception {
    TestComparisons.assertEqual(true, true);
    TestComparisons.assertEqual(false, false);
  }

  @Test
  void testCompareBooleanWithStringBoolean() throws Exception {
    TestComparisons.assertEqual(true, "true");
  }

  @Test
  void testCompareDifferentBooleans() throws Exception {
    assertDifferent(true, false, """
                                 Comparison errors:
                                  - .: Expecting false, got true
                                 expected: 0
                                 but was : 1\
                                 """);
  }

  @Test
  void testCompareComparable() throws Exception {
    TestComparisons.assertEqual(new ComparableType(" abc "), new ComparableType("abc"));
  }

  @Test
  void testCompareDifferentComparable() throws Exception {
    assertDifferent(123, "abc", """
                                Comparison errors:
                                 - .: Expecting abc, got 123
                                expected: 0
                                but was : 1\
                                """);
  }

  @Test
  void testCompareNonComparable() throws Exception {
    TestComparisons.assertEqual(new NonComparableType("abc"), new NonComparableType("abc"));
  }

  @Test
  void testCompareLists() throws Exception {
    TestComparisons.assertEqual(List.of("a", "b", "c"), List.of("a", "b", "c"));
  }

  @Test
  void testCompareListsDifferentOrder() throws Exception {
    TestComparisons.assertEqual(List.of("a", "b", "c"), List.of("c", "a", "b"));
  }

  @Test
  void testCompareListsDifferentOrderNotAllowed() throws Exception {
    assertDifferent(
        new Context(EnumFlags.of(Option.IN_ORDER, Option.COLLECT_ERRORS)),
        List.of("a", "b", "c"),
        List.of("c", "a", "b"),
        """
        Comparison errors:
         - ./0: Expecting c, got a
         - ./1: Expecting a, got b
         - ./2: Expecting b, got c
        expected: 0
        but was : 1\
        """
    );
  }

  @Test
  void testCompareListsAndSet() throws Exception {
    TestComparisons.assertEqual(List.of("a", "b", "c"), Set.of("a", "b", "c"));
  }

  @Test
  void testCompareListsExtraValue() throws Exception {
    assertDifferent(List.of("a", "b", "c"), List.of("a", "b"), """
                                                               Comparison errors:
                                                                - .: Expecting a list with 2 elements, got 3
                                                                - ./2: Got c, but wasn't expecting a value
                                                               expected: 0
                                                               but was : 1\
                                                               """);
  }

  @Test
  void testCompareListsMissingValue() throws Exception {
    assertDifferent(List.of("a", "b"), List.of("a", "b", "c"), """
                                                               Comparison errors:
                                                                - .: Expecting a list with 3 elements, got 2
                                                                - ./2: Expecting c, but value was missing
                                                               expected: 0
                                                               but was : 1\
                                                               """);
  }

  @Test
  void testCompareListsDifferentSizeFailFast() throws Exception {
    assertDifferent(
        new Context(),
        List.of("a", "b", "c"),
        List.of("a", "b"),
        """
        Comparison errors:
        expected: 0
        but was : 1\
        """
    );
  }

  @Test
  void testCompareMaps() throws Exception {
    TestComparisons.assertEqual(
        Map.of("k1", "v1", "k2", 2),
        Map.of("k1", "v1", "k2", 2)
    );
  }

  @Test
  void testCompareMapsDifferentSize() throws Exception {
    assertDifferent(
        Map.of("k1", "v1", "k2", 2),
        Map.of("k1", "v1"),
        """
        Comparison errors:
         - .: Expecting a map with 1 entries, got 2
         - ./k2: Got entry for key k2: 2, but none was missing
        expected: 0
        but was : 1\
        """
    );
  }

  @Test
  void testCompareDifferentMaps() throws Exception {
    assertDifferent(
        Map.of("k1", "v1", "k2", 2),
        Map.of("k1", "v2", "k2", 2),
        """
        Comparison errors:
         - ./k1: Expecting v2, got v1
        expected: 0
        but was : 1\
        """
    );
  }

  @Test
  void testCompareMapsDifferentSizeFailFast() throws Exception {
    assertDifferent(
        new Context(),
        Map.of("k1", "v1", "k2", 2),
        Map.of("k1", "v1"),
        """
        Comparison errors:
        expected: 0
        but was : 1\
        """
    );
  }

  @Test
  void testCompareMapsDifferentEntriesFailFast() throws Exception {
    assertDifferent(
        new Context(),
        Map.of("k1", "v1", "k2", 2),
        ImmutableMap.of("k1", "v2", "k2", 3),
        """
        Comparison errors:
        expected: 0
        but was : 1\
        """
    );
  }

  @Test
  void testCompareMapAndList() throws Exception {
    assertDifferent(
        ImmutableMap.of("k1", "v1", "k2", 2),
        List.of("a", "b", "c"),
        """
        Comparison errors:
         - .: Expecting [a, b, c], got {k1=v1, k2=2}
        expected: 0
        but was : 1\
        """
    );
  }

  @Test
  void testComparePropertyBasedObjects() throws Exception {
    TestComparisons.assertEqual(
        new PropertyObject("str1", 123, true),
        new PropertyObject("str1", 123, true)
    );
  }

  @Test
  void testCompareDifferentPropertyBasedObjects() throws Exception {
    assertDifferent(
        new PropertyObject("str1", 123, true),
        new PropertyObject("str2", 456, false),
        """
        Comparison errors:
         - ./str: Expecting str2, got str1
         - ./num: Expecting 456, got 123
         - ./bool: Expecting false, got true
        expected: 0
        but was : 1\
        """
    );
  }

  private void assertDifferent(Object value, Object expected, String message) {
    Truth.assertThat(Assertions.assertThrows(AssertionError.class, () -> TestComparisons.assertEqual(value, expected)))
        .hasMessageThat()
        .isEqualTo(message);
  }

  private void assertDifferent(Context context, Object value, Object expected, String message) {
    Truth.assertThat(Assertions.assertThrows(AssertionError.class, () -> TestComparisons.assertEqual(context, value, expected)))
        .hasMessageThat()
        .isEqualTo(message);
  }

  private record ComparableType(String str) implements Comparable<ComparableType> {

    @Override
    public int compareTo(@Nonnull ComparableType o) {
      return str.trim().compareTo(o.str().trim());
    }

  }

  private record NonComparableType(String str) {}

  private record PropertyObject(String str, int num, boolean bool) implements PropertyBasedObject<PropertyObject> {

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <V> V getTopLevel(@Nonnull String name) {
      return (V) switch (name) {
        case "str" -> str();
        case "num" -> num();
        case "bool" -> bool();
        default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
      };
    }

    @Nonnull
    @Override
    public <V> PropertyObject withTopLevel(@Nonnull String name, @Nullable V value) {
      throw new UnsupportedBranchException("not implemented");
    }

    @Nonnull
    @Override
    public Set<String> propertyNames() {
      return ImmutableSet.of("str", "num", "bool");
    }

  }

}
