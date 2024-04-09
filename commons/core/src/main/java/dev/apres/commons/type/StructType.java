package dev.apres.scaffolding.type;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/**
 * Type representing a structure with predifined named attributes of a specific type.
 */
public record StructType(@Nonnull List<Attribute> attributes) implements ValueType {

  private static final Joiner JOINER = Joiner.on(", ");

  public StructType(Attribute attribute, Attribute... rest) {
    this(ImmutableList.<Attribute>builder().add(attribute).add(rest).build());
  }

  @Nonnull
  @Override
  public String name() {
    return Messages.format("Struct<{}>", JOINER.join(attributes));
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return Struct.class;
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public <T> Optional<T> convert(@Nonnull Object value) {
    if (value instanceof Map<?, ?> map) {
      ImmutableList.Builder<Object> values = ImmutableList.builder();
      for (Attribute attribute : attributes) {
        Object val = attribute.type().cast(map.get(attribute.name()));
        values.add(val == null ? Null.INSTANCE : val);
      }
      return Optional.of((T) new Struct(this, values.build()));
    }
    return Optional.empty();
  }

  /**
   * An named attribute of a struct.
   */
  public record Attribute(@Nonnull String name, @Nonnull ValueType type) {

    @Override
    public String toString() {
      return Messages.format("{}: {}", name, type.name());
    }

  }

  /**
   * A struct with its values for each attribute.
   */
  public record Struct(@Nonnull StructType type, @Nonnull List<Object> attributes) {

    public Struct {
      Check.that(type.attributes().size() == attributes.size())
          .otherwise(() -> SimpleMessage.of("Can't create {} with attributes {}", type, attributes), TypeException::new);
    }

    /**
     * Converts this struct into a {@link Map} where values are cast to their expected type.
     */
    @Nonnull
    public Map<String, Object> asMap() {
      Iterator<Attribute> attrItr = type.attributes().iterator();
      Iterator<Object> valuesItr = attributes.iterator();
      Map<String, Object> map = Maps.newHashMap();
      while (attrItr.hasNext()) {
        Attribute attribute = attrItr.next();
        map.put(attribute.name(), attribute.type().cast(valuesItr.next()));
      }
      return Collections.unmodifiableMap(map);
    }

  }

}
