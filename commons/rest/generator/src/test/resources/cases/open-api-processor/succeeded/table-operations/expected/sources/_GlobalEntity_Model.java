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
import java.time.ZonedDateTime;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;
import org.immutables.value.Value;

@Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntity", "dev.apres.scaffolding.model.generator.ModelProcessor" })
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
public abstract class _GlobalEntity_Model implements GlobalEntity {
  private static final Set<String> WRITABLE_PROPERTIES = ImmutableSet.<String>builder()
      .add("id")
      .add("foo")
      .build();

  private static final Set<String> PROPERTIES = ImmutableSet.<String>builder()
      .addAll(WRITABLE_PROPERTIES)
      .add("createdAt")
      .add("updatedAt")
      .add("deletedAt")
      .build();

  private static final Set<String> ALL_PROPERTIES = ImmutableSet.<String>builder()
      .addAll(PROPERTIES)
      .build();

  @Override
  @Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntity#id", "dev.apres.scaffolding.model.generator.ModelProcessor" })
  @Nullable
  @JsonProperty("id")
  public abstract UUID id();

  @Override
  @Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntity#foo", "dev.apres.scaffolding.model.generator.ModelProcessor" })
  @Nullable
  @JsonProperty("foo")
  public abstract String foo();

  @Override
  @Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntity#createdAt", "dev.apres.scaffolding.model.generator.ModelProcessor" })
  @Nullable
  @JsonProperty("createdAt")
  public abstract ZonedDateTime createdAt();

  @Override
  @Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntity#updatedAt", "dev.apres.scaffolding.model.generator.ModelProcessor" })
  @Nullable
  @JsonProperty("updatedAt")
  public abstract ZonedDateTime updatedAt();

  @Override
  @Generated({ "dev.apres.scaffolding.rest.generator.test.models.GlobalEntity#deletedAt", "dev.apres.scaffolding.model.generator.ModelProcessor" })
  @Nullable
  @JsonProperty("deletedAt")
  public abstract ZonedDateTime deletedAt();

  public abstract GlobalEntity withId(UUID id);

  public abstract GlobalEntity withFoo(String foo);

  @Override
  @Nullable
  @SuppressWarnings({ "unchecked" })
  public <V> V getTopLevel(String name) {
    return (V) switch(name) {
      case "id" -> id();
      case "foo" -> foo();
      case "createdAt" -> createdAt();
      case "updatedAt" -> updatedAt();
      case "deletedAt" -> deletedAt();
      default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
    }
        ;
  }

  @Override
  @Nonnull
  @SuppressWarnings({ "unchecked", "cast" })
  public <V> GlobalEntity withTopLevel(String name, V value) {
    return switch(name) {
      case "id" -> withId((UUID) value);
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
    entries.add(new AbstractMap.SimpleImmutableEntry<>("id", id()));
    entries.add(new AbstractMap.SimpleImmutableEntry<>("foo", foo()));
    entries.add(new AbstractMap.SimpleImmutableEntry<>("createdAt", createdAt()));
    entries.add(new AbstractMap.SimpleImmutableEntry<>("updatedAt", updatedAt()));
    entries.add(new AbstractMap.SimpleImmutableEntry<>("deletedAt", deletedAt()));
    return entries.build();
  }
}
