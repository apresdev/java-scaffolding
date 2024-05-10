package dev.apres.scaffolding.rest.generator.test.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import dev.apres.scaffolding.property.PropertyResolver;
import java.lang.Iterable;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;
import org.immutables.value.Value;

@Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntityInput", "dev.apres.scaffolding.model.generator.ModelProcessor" })
@Value.Immutable(
    lazyhash = true
)
@Value.Style(
    get = {},
    set = "with*",
    typeAbstract = "_*_Model",
    typeImmutable = "_*",
    passAnnotations = { Nullable.class, Nonnull.class },
    visibility = Value.Style.ImplementationVisibility.SAME,
    builderVisibility = Value.Style.BuilderVisibility.SAME,
    depluralize = true,
    depluralizeDictionary = {  },
    redactedMask = "***"
)
@JsonSerialize
@JsonIgnoreProperties(
    ignoreUnknown = true
)
public abstract class _GlobalEntityInput_Model implements GlobalEntityInput {
  private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
      .add("foo")
      .build();

  private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
      .addAll(WRITABLE_PROPERTIES)
      .build();

  private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
      .addAll(PROPERTIES)
      .build();

  @Override
  @Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntityInput#foo", "dev.apres.scaffolding.model.generator.ModelProcessor" })
  @Nullable
  @JsonProperty("foo")
  public abstract String foo();

  public abstract GlobalEntityInput withFoo(String foo);

  @Override
  @Nullable
  @SuppressWarnings({ "unchecked" })
  public <V> V getTopLevel(String name) {
    return (V) switch(name) {
      case "foo" -> foo();
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    }
        ;
  }

  @Override
  @Nonnull
  @SuppressWarnings({ "unchecked", "cast" })
  public <V> GlobalEntityInput withTopLevel(String name, V value) {
    return switch(name) {
      case "foo" -> withFoo((String) value);
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    }
        ;
  }

  @Override
  @Nonnull
  public Set<String> propertyNames() {
    return PROPERTIES;
  }

  @Override
  @Nonnull
  public Set<String> propertyNamesAndAliases() {
    return ALL_PROPERTIES;
  }

  @Override
  @Nonnull
  public Set<String> writablePropertyNames() {
    return WRITABLE_PROPERTIES;
  }

  @Override
  @Nonnull
  public Iterable<Map.Entry<String, Object>> entries() {
    var entries = ImmutableList.<Map.Entry<String, Object>>builder();
    entries.add(new AbstractMap.SimpleImmutableEntry<>("foo", foo()));
    return entries.build();
  }
}
