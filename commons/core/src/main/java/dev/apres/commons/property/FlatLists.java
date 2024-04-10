package dev.apres.scaffolding.property;

import java.util.List;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.property.Dictionary.DictionaryWriter;
import dev.apres.scaffolding.property.MapPropertyResolver.FlatOptions;
import dev.apres.scaffolding.util.Check;

// internal utility to help deal with flat lists
/* default */ final class FlatLists {

  private FlatLists() {
    throw new AssertionError();
  }

  /* default */ static Object computeListValue(int position, Property parent, Property child, Object existing, Object value, FlatOptions options) {
    MapList mapList = toMapList(parent, existing);
    Object element;
    if (child == null) {
      element = value;
    } else {
      int n = listElement(child);
      if (n == -1) {
        Object existingValue = mapList.get(position);
        Check.that(existingValue == null || existingValue instanceof DictionaryWriter)
            .otherwise(() -> SimpleMessage.of("Can't update element value {} in list, existing value is not a map: {}", parent, existingValue));
        DictionaryWriter writer = (DictionaryWriter) existingValue;
        if (writer == null) {
          writer = Dictionary.writer();
        }
        MapPropertyResolver.INSTANCE.putInDictionary(writer, child, value, options);
        element = writer;
      } else {
        element = computeListValue(n, parent, child.child(), mapList.get(position), value, options);
      }
    }
    mapList.add(position, element);

    return mapList;
  }

  /* default */ static MapList toMapList(Property parent, Object existing) {
    MapList mapList;
    if (existing == null) {
      mapList = new MapList();
    } else {
      if (existing instanceof List<?> list) {
        mapList = new MapList(list);
      } else if (existing instanceof MapList map) {
        mapList = map;
      } else {
        throw new InvalidArgumentException(SimpleMessage.of("Can't add {} to a list, existing value is not a list: {}", parent, existing));
      }
    }
    return mapList;
  }

  @SuppressWarnings("PMD.EmptyCatchBlock")
  /* default */ static int listElement(Property property) {
    if (property != null) {
      try {
        int n = Integer.parseInt(property.topLevelName());
        if (n >= 0) {
          return n;
        }
      } catch (NumberFormatException e) {
        // ignore
      }
    }
    return -1;
  }

}
