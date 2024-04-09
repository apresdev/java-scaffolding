package dev.apres.scaffolding.property;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;

import dev.apres.scaffolding.Null;

// helper to build a list of unknown size, with elements potentially out of order
/* default */ class MapList {

  private final Map<Integer, Object> elements;

  /* default */ MapList() {
    super();
    this.elements = Maps.newTreeMap();
  }

  /* default */ MapList(Iterable<?> elements) {
    this();
    for (int i = 0; i < Iterables.size(elements); i++) {
      this.elements.put(i, Iterables.get(elements, i));
    }
  }

  /* default */ void add(int position, Object element) {
    elements.put(position, element);
  }

  /* default */ Object get(int position) {
    return elements.get(position);
  }

  /* default */ List<Object> asList() {
    ImmutableList.Builder<Object> list = ImmutableList.builder();
    int size = 0;
    for (Entry<Integer, Object> element : elements.entrySet()) {
      int position = element.getKey();
      for (int i = size; i < position; i++) {
        list.add(Null.INSTANCE);
        size++;
      }
      list.add(element.getValue());
      size++;
    }
    return list.build();
  }

}
