package dev.apres.scaffolding.type.comparator;

import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.StreamSupport;

import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.type.ValueAndType;
import dev.apres.scaffolding.type.comparator.Context.Option;
import dev.apres.scaffolding.util.Maths;

@SuppressWarnings({ "PMD.GuardLogStatement", "PMD.GodClass" })
public final class TypedValueComparator implements ValueComparator {

  public static final ValueComparator INSTANCE = new TypedValueComparator();

  private TypedValueComparator() {
    super();
  }

  @Override
  public int compare(Object value, Object expected, Context context) {
    return compareRaw(value, expected, context);
  }

  private int compareRaw(Object value, Object expected, Context context) {
    return comparePossiblyNull(value, expected, context, this::compareNonNulls);
  }

  @SuppressWarnings("PMD.CompareObjectsWithEquals")
  private int comparePossiblyNull(Object value, Object expected, Context context, ValueComparator nonNullComparator) {
    int res;
    if (value == expected || Null.isNull(value) && Null.isNull(expected)) {
      res = 0;
    } else if (Null.isNull(value)) {
      context.error(SimpleMessage.of("Expecting {}, got null", expected));
      res = -1;
    } else if (Null.isNull(expected)) {
      context.error(SimpleMessage.of("Expecting null, got {}", value));
      res = 1;
    } else {
      res = nonNullComparator.compare(value, expected, context);
    }
    return res;
  }

  private int compareNonNulls(Object value, Object expected, Context context) {
    int res;
    if (value instanceof Number n1 && expected instanceof Number n2) {
      res = compareNumbers(n1, n2, context);
    } else {
      res = compareTyped(ValueAndType.inferType(value), ValueAndType.inferType(expected), context);
    }
    return res;
  }

  private int compareTyped(ValueAndType value, ValueAndType expected, Context context) {
    Object obj = value.value();
    Object other = expected.value();
    return comparePossiblyNull(obj, other, context, this::compareTyped);
  }

  @SuppressWarnings({ "unchecked", "PMD.CyclomaticComplexity", "PMD.CognitiveComplexity" })
  private int compareTyped(Object value, Object expected, Context context) {
    int res;
    if (value instanceof Number n1 && expected instanceof Number n2) {
      res = compareNumbers(n1, n2, context);
    } else if (value instanceof Boolean bool1 && expected instanceof Boolean bool2) {
      res = context.record(bool1.compareTo(bool2), bool1, bool2);
    } else if (value instanceof String str1 && expected instanceof String str2) {
      res = context.record(str1.compareTo(str2), str1, str2);
    } else if (value instanceof Iterable<?> list1 && expected instanceof Iterable<?> list2) {
      res = compareIterables(list1, list2, context);
    } else if (value instanceof Map<?, ?> map1 && expected instanceof Map<?, ?> map2) {
      res = compareMaps(map1, map2, context);
    } else if (value instanceof PropertyBasedObject<?> obj1 && expected instanceof PropertyBasedObject<?> obj2) {
      res = compareProperties(obj1, obj2, context);
    } else if (value instanceof Comparable<?> comparable1
               && expected instanceof Comparable<?> comparable2
               && comparable1.getClass().equals(comparable2.getClass())) {
      res = context.record(((Comparable<Object>) comparable1).compareTo(comparable2), comparable1, comparable2);
    } else {
      res = context.compare(value, expected);
    }
    return res;
  }

  private int compareNumbers(Number value, Number expected, Context context) {
    int res = Maths.compare(value, expected);
    return context.record(res, value, expected);
  }

  @SuppressWarnings("PMD.CyclomaticComplexity")
  private int compareIterables(Iterable<?> value, Iterable<?> expected, Context context) {
    int size1 = Iterables.size(value);
    int size2 = Iterables.size(expected);
    boolean res = context.record(
        Integer.compare(size1, size2),
        () -> SimpleMessage.of("Expecting a list with {} elements, got {}", size2, size1)
    ) == 0;
    if (context.collectErrors(res)) {
      Iterator<?> it1 = ordered(value, context);
      Iterator<?> it2 = ordered(expected, context);
      int pos = 0;
      while (context.collectErrors(res) && it1.hasNext() && it2.hasNext()) {
        context.push(pos);
        res &= compare(it1.next(), it2.next(), context) == 0;
        context.pop();
        pos++;
      }
      while (context.collectErrors(res) && it1.hasNext()) {
        res = false;
        context.push(pos);
        context.error(SimpleMessage.of("Got {}, but wasn't expecting a value", it1.next()));
        context.pop();
        pos++;
      }
      while (context.collectErrors(res) && it2.hasNext()) {
        res = false;
        context.push(pos);
        context.error(SimpleMessage.of("Expecting {}, but value was missing", it2.next()));
        context.pop();
        pos++;
      }
    }
    return res ? 0 : 1;
  }

  private Iterator<?> ordered(Iterable<?> iterable, Context context) {
    if (context.options().has(Option.IN_ORDER)) {
      return iterable.iterator();
    }
    return StreamSupport.stream(iterable.spliterator(), false)
        .sorted(Comparator.comparing(Object::toString))
        .iterator();
  }

  private int compareMaps(Map<?, ?> value, Map<?, ?> expected, Context context) {
    return compareEntries(
        value,
        expected,
        context,
        Map::size,
        m -> entries(m.entrySet()),
        Map::get,
        Map::keySet
    );
  }

  private int compareProperties(PropertyBasedObject<?> value, PropertyBasedObject<?> expected, Context context) {
    return compareEntries(
        value,
        expected,
        context,
        obj -> obj.propertyNames().size(),
        obj -> entries(obj.entries()),
        (obj, key) -> obj.get(String.valueOf(key)),
        PropertyBasedObject::propertyNames
    );
  }

  @SuppressWarnings("unchecked")
  private Iterable<Entry<?, ?>> entries(Iterable<?> entries) {
    return (Iterable<Entry<?, ?>>) entries;
  }

  private <T> int compareEntries(
      T value,
      T expected,
      Context context,
      Function<? super T, Integer> size,
      Function<? super T, ? extends Iterable<Entry<?, ?>>> entries,
      BiFunction<? super T, Object, Object> get,
      Function<? super T, ? extends Set<?>> keys
  ) {
    int size1 = size.apply(value);
    int size2 = size.apply(expected);
    boolean res = context.record(
        Integer.compare(size1, size2),
        () -> SimpleMessage.of("Expecting a map with {} entries, got {}", size2, size1)
    ) == 0;
    if (context.collectErrors(res)) {
      for (Entry<?, ?> entry : entries.apply(expected)) {
        Object key = entry.getKey();
        context.push(key);
        res &= compare(get.apply(value, key), entry.getValue(), context) == 0;
        if (!context.collectErrors(res)) {
          break;
        }
        context.pop();
      }
      for (Object key : Sets.difference(keys.apply(value), keys.apply(expected))) {
        res = false;
        context.push(key);
        context.error(SimpleMessage.of("Got entry for key {}: {}, but none was missing", key, get.apply(value, key)));
        context.pop();
      }
    }
    return res ? 0 : 1;
  }

}
