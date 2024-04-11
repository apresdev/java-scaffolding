package dev.apres.scaffolding.merge;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import javax.annotation.Nullable;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Loop;

/* default */ final class AppendMergeStrategy implements MergeStrategy {

  // key that can be included in the override data to specify the merge behaviour for maps and lists
  private static final String MERGE_KEY = "__merge";
  // if the value of __merge is override, then the base value is ignored, and the override value is returned
  private static final String OVERRIDE = "override";
  // key that can be included in the override data to specify the items to remove from a map of list
  // it can be specified as a list, or a comma-separated string
  // for maps, the values are keys of the base map to remove
  // for lists, the values are either the items to remove themselves,
  // or when the elements are maps, the value of an entry identified with the key specified by the __id key
  private static final String REMOVE_KEY = "__remove";
  // key to specify the entry to look up in maps to get the value of an item identifier in a list
  // when an identifier key is specified, the values to remove should reference the identifier value
  // and items with the same identifier in the base and override list are merged together
  private static final String IDENTIFIER_KEY = "__id";
  private static final Splitter COMMA_SPLITTER = Splitter.on(',').trimResults().omitEmptyStrings();

  /* default */ static final MergeStrategy INSTANCE = new AppendMergeStrategy();

  private AppendMergeStrategy() {
    super();
  }

  @Nullable
  @Override
  public Object merge(@Nullable Object base, @Nullable Object override) {
    Object merged;
    if (override == null) {
      merged = base;
    } else if (base instanceof Map<?, ?> baseMap && override instanceof Map<?, ?> overrideMap) {
      merged = mergeMaps(baseMap, overrideMap);
    } else if (base instanceof Iterable<?> baseIterable && override instanceof Iterable<?> overrideIterable) {
      merged = mergeIterables(baseIterable, overrideIterable);
    } else {
      merged = override;
    }
    return merged;
  }

  private Map<?, ?> mergeMaps(Map<?, ?> base, Map<?, ?> override) {
    Object action = override.get(MERGE_KEY);
    if (action != null && OVERRIDE.equalsIgnoreCase(String.valueOf(action))) {
      // request to clear the base map, which is just using the override map
      // just remove the __merge key
      return Loop.filterByKey(override, key -> !MERGE_KEY.equals(key));
    }
    // merge the 2 maps, checking for potential keys to remove from the base map specified with the '__remove' entry
    Collection<?> keysToIgnore = toRemove(override);
    Set<Object> overrideKeys = Sets.newLinkedHashSet(override.keySet());
    // always ignore the __merge and __remove keys
    overrideKeys.remove(MERGE_KEY);
    overrideKeys.remove(REMOVE_KEY);
    Map<Object, Object> merged = Maps.newLinkedHashMap();
    // add entries from the base map
    for (Entry<?, ?> entry : base.entrySet()) {
      Object key = entry.getKey();
      if (keysToIgnore.contains(key)) {
        // if the key is ignored, skip it
        continue;
      }
      if (overrideKeys.remove(key)) {
        // if the override map has an entry for that key, merge the values
        merged.put(key, merge(entry.getValue(), override.get(key)));
      } else {
        // otherwise use the base value
        merged.put(key, entry.getValue());
      }
    }
    // add all remaining keys from the override map
    for (Object key : overrideKeys) {
      merged.put(key, override.get(key));
    }
    return merged;
  }

  private Collection<?> toRemove(Map<?, ?> override) {
    Object remove = override.get(REMOVE_KEY);
    if (remove != null) {
      // accept either list of values
      if (remove instanceof Iterable<?> iterable) {
        return ImmutableList.copyOf(iterable);
      }
      // comma-separated string
      return COMMA_SPLITTER.splitToList(String.valueOf(remove));
    }
    return List.of();
  }

  private Iterable<?> mergeIterables(Iterable<?> base, Iterable<?> override) {
    // loop once through the override elements to check if there is a map providing merge instructions
    List<Object> overrideList = Lists.newArrayList(override);
    Iterator<Object> it = overrideList.iterator();
    while (it.hasNext()) {
      Object element = it.next();
      if (element instanceof Map<?, ?> map) {
        Object action = map.get(MERGE_KEY);
        if (action != null && OVERRIDE.equalsIgnoreCase(String.valueOf(action))) {
          // merge keys indicates to override the list, remove the map entry from the override list and return it
          it.remove();
          return List.copyOf(overrideList);
        }
        Collection<?> toRemove = toRemove(map);
        Object id = map.get(IDENTIFIER_KEY);
        if (!toRemove.isEmpty() || id != null) {
          // there is a __remove and/or __id key, merge the lists accordingly
          it.remove();
          return mergeIterables(base, overrideList, id, toRemove);
        }
      }
    }
    // there are no instructions, append the 2 lists together
    ImmutableList.Builder<Object> merged = ImmutableList.builder();
    base.forEach(merged::add);
    override.forEach(merged::add);
    return merged.build();
  }

  private Iterable<?> mergeIterables(Iterable<?> base, Iterable<?> override, Object id, Collection<?> toRemove) {
    ImmutableList.Builder<Object> merged = ImmutableList.builder();
    if (id == null) {
      // no ID specified, remove the elements to remove from the base list
      for (Object element : base) {
        if (toRemove.contains(element)) {
          continue;
        }
        merged.add(element);
      }
      // and append all elements from the override list
      override.forEach(merged::add);
    } else {
      // index both lists by their identifiers
      Map<?, ?> indexedBase = index(base, id);
      Map<?, ?> indexedOverride = index(override, id);
      // remove the entries from the base map
      toRemove.forEach(indexedBase::remove);
      merged.addAll(mergeMaps(indexedBase, indexedOverride).values());
    }
    return merged.build();
  }

  private Map<?, ?> index(Iterable<?> elements, Object idKey) {
    Map<Object, Object> indexed = Maps.newLinkedHashMap();
    for (Object element : elements) {
      Check.that(element instanceof Map<?, ?>)
          .otherwise(() -> SimpleMessage.of("Can't look up the identifier or a list element that is not a map: ", element));
      Object identifier = ((Map<?, ?>) element).get(idKey);
      Check.that(identifier != null)
          .otherwise(() -> SimpleMessage.of("Element identifier '{}' cannot be null in {}", idKey, element));
      indexed.put(identifier, element);
    }
    return indexed;
  }

}
