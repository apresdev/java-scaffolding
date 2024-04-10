package dev.apres.scaffolding.property;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

record MyPropertyObject(
    @Nonnull String str,
    @Nullable MyPropertyObject nested,
    @Nonnull Map<String, MyPropertyObject> map,
    @Nonnull List<MyPropertyObject> list
) implements PropertyBasedObject<MyPropertyObject> {

  MyPropertyObject(@Nonnull String str) {
    this(str, null, Map.of(), List.of());
  }

  @Nullable
  @Override
  @SuppressWarnings("unchecked")
  public <V> V getTopLevel(@Nonnull String name) {
    return (V) switch (name) {
      case "str" -> str();
      case "nested" -> nested();
      case "map" -> map();
      case "list" -> list();
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Nonnull
  @Override
  @SuppressWarnings("unchecked")
  public <V> MyPropertyObject withTopLevel(@Nonnull String name, @Nullable V value) {
    return switch (name) {
      case "str" -> new MyPropertyObject((String) value, nested, map, list);
      case "nested" -> new MyPropertyObject(str, (MyPropertyObject) value, map, list);
      case "map" -> new MyPropertyObject(str, nested, (Map<String, MyPropertyObject>) value, list);
      case "list" -> new MyPropertyObject(str, nested, map, (List<MyPropertyObject>) value);
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    };
  }

  @Override
  public Set<String> propertyNames() {
    return Set.of("str", "nested", "map", "list");
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public <V> V create(String name) {
    if ("nested".equals(name)) {
      return (V) new MyPropertyObject("");
    }
    return PropertyBasedObject.super.create(name);
  }

}
