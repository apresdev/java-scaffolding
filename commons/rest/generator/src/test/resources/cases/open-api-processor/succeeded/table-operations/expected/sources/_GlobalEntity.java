package dev.apres.scaffolding.rest.generator.test.models;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.MoreObjects;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.Var;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Updateable;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.CheckReturnValue;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import javax.annotation.concurrent.Immutable;
import javax.annotation.concurrent.NotThreadSafe;
import org.immutables.value.Generated;

/**
 * Immutable implementation of {@link _GlobalEntity_Model}.
 * <p>
 * Use the builder to create immutable instances:
 * {@code _GlobalEntity.builder()}.
 */
@Generated(from = "_GlobalEntity_Model", generator = "Immutables")
@SuppressWarnings({"all"})
@SuppressFBWarnings
@ParametersAreNonnullByDefault
@javax.annotation.processing.Generated("org.immutables.processor.ProxyProcessor")
@Immutable
@CheckReturnValue
@JsonIgnoreProperties(ignoreUnknown = true)
public final class _GlobalEntity extends dev.apres.scaffolding.rest.generator.test.models._GlobalEntity_Model {
  private final @Nullable UUID id;
  private final @Nullable String foo;
  private final @Nullable ZonedDateTime createdAt;
  private final @Nullable ZonedDateTime updatedAt;
  private final @Nullable ZonedDateTime deletedAt;
  @SuppressWarnings("Immutable")
  private transient int hashCode; // hashCode lazily computed

  private _GlobalEntity(
      @Nullable UUID id,
      @Nullable String foo,
      @Nullable ZonedDateTime createdAt,
      @Nullable ZonedDateTime updatedAt,
      @Nullable ZonedDateTime deletedAt) {
    this.id = id;
    this.foo = foo;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
    this.deletedAt = deletedAt;
  }

  /**
   * @return The value of the {@code id} attribute
   */
  @JsonProperty("id")
  @Override
  public @Nullable UUID id() {
    return id;
  }

  /**
   * @return The value of the {@code foo} attribute
   */
  @JsonProperty("foo")
  @Override
  public @Nullable String foo() {
    return foo;
  }

  /**
   * @return The value of the {@code createdAt} attribute
   */
  @JsonProperty("createdAt")
  @Override
  public @Nullable ZonedDateTime createdAt() {
    return createdAt;
  }

  /**
   * @return The value of the {@code updatedAt} attribute
   */
  @JsonProperty("updatedAt")
  @Override
  public @Nullable ZonedDateTime updatedAt() {
    return updatedAt;
  }

  /**
   * @return The value of the {@code deletedAt} attribute
   */
  @JsonProperty("deletedAt")
  @Override
  public @Nullable ZonedDateTime deletedAt() {
    return deletedAt;
  }

  /**
   * Copy the current immutable object by setting a value for the {@link _GlobalEntity_Model#id() id} attribute.
   * A shallow reference equality check is used to prevent copying of the same value by returning {@code this}.
   * @param value A new value for id (can be {@code null})
   * @return A modified copy of the {@code this} object
   */
  public final _GlobalEntity withId(@Nullable UUID value) {
    if (this.id == value) return this;
    return new _GlobalEntity(value, this.foo, this.createdAt, this.updatedAt, this.deletedAt);
  }

  /**
   * Copy the current immutable object by setting a value for the {@link _GlobalEntity_Model#foo() foo} attribute.
   * An equals check used to prevent copying of the same value by returning {@code this}.
   * @param value A new value for foo (can be {@code null})
   * @return A modified copy of the {@code this} object
   */
  public final _GlobalEntity withFoo(@Nullable String value) {
    if (Objects.equals(this.foo, value)) return this;
    return new _GlobalEntity(this.id, value, this.createdAt, this.updatedAt, this.deletedAt);
  }

  /**
   * Copy the current immutable object by setting a value for the {@link _GlobalEntity_Model#createdAt() createdAt} attribute.
   * A shallow reference equality check is used to prevent copying of the same value by returning {@code this}.
   * @param value A new value for createdAt (can be {@code null})
   * @return A modified copy of the {@code this} object
   */
  public final _GlobalEntity withCreatedAt(@Nullable ZonedDateTime value) {
    if (this.createdAt == value) return this;
    return new _GlobalEntity(this.id, this.foo, value, this.updatedAt, this.deletedAt);
  }

  /**
   * Copy the current immutable object by setting a value for the {@link _GlobalEntity_Model#updatedAt() updatedAt} attribute.
   * A shallow reference equality check is used to prevent copying of the same value by returning {@code this}.
   * @param value A new value for updatedAt (can be {@code null})
   * @return A modified copy of the {@code this} object
   */
  public final _GlobalEntity withUpdatedAt(@Nullable ZonedDateTime value) {
    if (this.updatedAt == value) return this;
    return new _GlobalEntity(this.id, this.foo, this.createdAt, value, this.deletedAt);
  }

  /**
   * Copy the current immutable object by setting a value for the {@link _GlobalEntity_Model#deletedAt() deletedAt} attribute.
   * A shallow reference equality check is used to prevent copying of the same value by returning {@code this}.
   * @param value A new value for deletedAt (can be {@code null})
   * @return A modified copy of the {@code this} object
   */
  public final _GlobalEntity withDeletedAt(@Nullable ZonedDateTime value) {
    if (this.deletedAt == value) return this;
    return new _GlobalEntity(this.id, this.foo, this.createdAt, this.updatedAt, value);
  }

  /**
   * This instance is equal to all instances of {@code _GlobalEntity} that have equal attribute values.
   * @return {@code true} if {@code this} is equal to {@code another} instance
   */
  @Override
  public boolean equals(@Nullable Object another) {
    if (this == another) return true;
    return another instanceof _GlobalEntity
           && equalTo(0, (_GlobalEntity) another);
  }

  private boolean equalTo(int synthetic, _GlobalEntity another) {
    if (hashCode != 0 && another.hashCode != 0 && hashCode != another.hashCode) return false;
    return Objects.equals(id, another.id)
           && Objects.equals(foo, another.foo)
           && Objects.equals(createdAt, another.createdAt)
           && Objects.equals(updatedAt, another.updatedAt)
           && Objects.equals(deletedAt, another.deletedAt);
  }

  /**
   * Returns a lazily computed hash code from attributes: {@code id}, {@code foo}, {@code createdAt}, {@code updatedAt}, {@code deletedAt}.
   * @return hashCode value
   */
  @Override
  public int hashCode() {
    int h = this.hashCode;
    if (h == 0) {
      h = computeHashCode();
      this.hashCode = h;
    }
    return h;
  }

  private int computeHashCode() {
    @Var int h = 5381;
    h += (h << 5) + Objects.hashCode(id);
    h += (h << 5) + Objects.hashCode(foo);
    h += (h << 5) + Objects.hashCode(createdAt);
    h += (h << 5) + Objects.hashCode(updatedAt);
    h += (h << 5) + Objects.hashCode(deletedAt);
    return h;
  }

  /**
   * Prints the immutable value {@code GlobalEntity} with attribute values.
   * @return A string representation of the value
   */
  @Override
  public String toString() {
    return MoreObjects.toStringHelper("GlobalEntity")
        .omitNullValues()
        .add("id", id)
        .add("foo", foo)
        .add("createdAt", createdAt)
        .add("updatedAt", updatedAt)
        .add("deletedAt", deletedAt)
        .toString();
  }

  /**
   * Utility type used to correctly read immutable object from JSON representation.
   * @deprecated Do not use this type directly, it exists only for the <em>Jackson</em>-binding infrastructure
   */
  @Generated(from = "_GlobalEntity_Model", generator = "Immutables")
  @Deprecated
  @SuppressWarnings("Immutable")
  @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.NONE)
  static final class Json extends dev.apres.scaffolding.rest.generator.test.models._GlobalEntity_Model {
    @Nullable UUID id;
    @Nullable String foo;
    @Nullable ZonedDateTime createdAt;
    @Nullable ZonedDateTime updatedAt;
    @Nullable ZonedDateTime deletedAt;
    @JsonProperty("id")
    public void setId(@Nullable UUID id) {
      this.id = id;
    }
    @JsonProperty("foo")
    public void setFoo(@Nullable String foo) {
      this.foo = foo;
    }
    @JsonProperty("createdAt")
    public void setCreatedAt(@Nullable ZonedDateTime createdAt) {
      this.createdAt = createdAt;
    }
    @JsonProperty("updatedAt")
    public void setUpdatedAt(@Nullable ZonedDateTime updatedAt) {
      this.updatedAt = updatedAt;
    }
    @JsonProperty("deletedAt")
    public void setDeletedAt(@Nullable ZonedDateTime deletedAt) {
      this.deletedAt = deletedAt;
    }
    @Override
    public GlobalEntity withId(UUID id) { throw new UnsupportedOperationException(); }
    @Override
    public GlobalEntity withFoo(String foo) { throw new UnsupportedOperationException(); }
    @Override
    public UUID id() { throw new UnsupportedOperationException(); }
    @Override
    public String foo() { throw new UnsupportedOperationException(); }
    @Override
    public ZonedDateTime createdAt() { throw new UnsupportedOperationException(); }
    @Override
    public ZonedDateTime updatedAt() { throw new UnsupportedOperationException(); }
    @Override
    public ZonedDateTime deletedAt() { throw new UnsupportedOperationException(); }
  }

  /**
   * @param json A JSON-bindable data structure
   * @return An immutable value type
   * @deprecated Do not use this method directly, it exists only for the <em>Jackson</em>-binding infrastructure
   */
  @Deprecated
  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  static _GlobalEntity fromJson(Json json) {
    _GlobalEntity.Builder builder = _GlobalEntity.builder();
    if (json.id != null) {
      builder.id(json.id);
    }
    if (json.foo != null) {
      builder.foo(json.foo);
    }
    if (json.createdAt != null) {
      builder.createdAt(json.createdAt);
    }
    if (json.updatedAt != null) {
      builder.updatedAt(json.updatedAt);
    }
    if (json.deletedAt != null) {
      builder.deletedAt(json.deletedAt);
    }
    return builder.build();
  }

  /**
   * Creates an immutable copy of a {@link _GlobalEntity_Model} value.
   * Uses accessors to get values to initialize the new immutable instance.
   * If an instance is already immutable, it is returned as is.
   * @param instance The instance to copy
   * @return A copied immutable GlobalEntity instance
   */
  public static _GlobalEntity copyOf(_GlobalEntity_Model instance) {
    if (instance instanceof _GlobalEntity) {
      return (_GlobalEntity) instance;
    }
    return _GlobalEntity.builder()
        .from(instance)
        .build();
  }

  /**
   * Creates a builder for {@link _GlobalEntity _GlobalEntity}.
   * <pre>
   * _GlobalEntity.builder()
   *    .id(UUID | null) // nullable {@link _GlobalEntity_Model#id() id}
   *    .foo(String | null) // nullable {@link _GlobalEntity_Model#foo() foo}
   *    .createdAt(java.time.ZonedDateTime | null) // nullable {@link _GlobalEntity_Model#createdAt() createdAt}
   *    .updatedAt(java.time.ZonedDateTime | null) // nullable {@link _GlobalEntity_Model#updatedAt() updatedAt}
   *    .deletedAt(java.time.ZonedDateTime | null) // nullable {@link _GlobalEntity_Model#deletedAt() deletedAt}
   *    .build();
   * </pre>
   * @return A new _GlobalEntity builder
   */
  public static _GlobalEntity.Builder builder() {
    return new _GlobalEntity.Builder();
  }

  /**
   * Builds instances of type {@link _GlobalEntity _GlobalEntity}.
   * Initialize attributes and then invoke the {@link #build()} method to create an
   * immutable instance.
   * <p><em>{@code Builder} is not thread-safe and generally should not be stored in a field or collection,
   * but instead used immediately to create instances.</em>
   */
  @Generated(from = "_GlobalEntity_Model", generator = "Immutables")
  @NotThreadSafe
  public static final class Builder {
    private @Nullable UUID id;
    private @Nullable String foo;
    private @Nullable ZonedDateTime createdAt;
    private @Nullable ZonedDateTime updatedAt;
    private @Nullable ZonedDateTime deletedAt;

    private Builder() {
    }

    /**
     * Fill a builder with attribute values from the provided {@code dev.apres.scaffolding.entity.Createable} instance.
     * @param instance The instance from which to copy values
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder from(Createable instance) {
      Objects.requireNonNull(instance, "instance");
      from((short) 0, (Object) instance);
      return this;
    }

    /**
     * Fill a builder with attribute values from the provided {@code dev.apres.scaffolding.entity.Deleteable} instance.
     * @param instance The instance from which to copy values
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder from(Deleteable instance) {
      Objects.requireNonNull(instance, "instance");
      from((short) 0, (Object) instance);
      return this;
    }

    /**
     * Fill a builder with attribute values from the provided {@code dev.apres.scaffolding.rest.generator.test.models._GlobalEntity_Model} instance.
     * @param instance The instance from which to copy values
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder from(dev.apres.scaffolding.rest.generator.test.models._GlobalEntity_Model instance) {
      Objects.requireNonNull(instance, "instance");
      from((short) 0, (Object) instance);
      return this;
    }

    /**
     * Fill a builder with attribute values from the provided {@code dev.apres.scaffolding.entity.Updateable} instance.
     * @param instance The instance from which to copy values
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder from(Updateable instance) {
      Objects.requireNonNull(instance, "instance");
      from((short) 0, (Object) instance);
      return this;
    }

    /**
     * Fill a builder with attribute values from the provided {@code dev.apres.scaffolding.rest.generator.test.models.GlobalEntity} instance.
     * @param instance The instance from which to copy values
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder from(GlobalEntity instance) {
      Objects.requireNonNull(instance, "instance");
      from((short) 0, (Object) instance);
      return this;
    }

    private void from(short _unused, Object object) {
      @Var long bits = 0;
      if (object instanceof Createable) {
        Createable instance = (Createable) object;
        if ((bits & 0x2L) == 0) {
          @Nullable ZonedDateTime createdAtValue = instance.createdAt();
          if (createdAtValue != null) {
            createdAt(createdAtValue);
          }
          bits |= 0x2L;
        }
      }
      if (object instanceof Deleteable) {
        Deleteable instance = (Deleteable) object;
        if ((bits & 0x4L) == 0) {
          @Nullable ZonedDateTime deletedAtValue = instance.deletedAt();
          if (deletedAtValue != null) {
            deletedAt(deletedAtValue);
          }
          bits |= 0x4L;
        }
      }
      if (object instanceof dev.apres.scaffolding.rest.generator.test.models._GlobalEntity_Model) {
        dev.apres.scaffolding.rest.generator.test.models._GlobalEntity_Model instance = (dev.apres.scaffolding.rest.generator.test.models._GlobalEntity_Model) object;
        if ((bits & 0x2L) == 0) {
          @Nullable ZonedDateTime createdAtValue = instance.createdAt();
          if (createdAtValue != null) {
            createdAt(createdAtValue);
          }
          bits |= 0x2L;
        }
        if ((bits & 0x4L) == 0) {
          @Nullable ZonedDateTime deletedAtValue = instance.deletedAt();
          if (deletedAtValue != null) {
            deletedAt(deletedAtValue);
          }
          bits |= 0x4L;
        }
        if ((bits & 0x8L) == 0) {
          @Nullable UUID idValue = instance.id();
          if (idValue != null) {
            id(idValue);
          }
          bits |= 0x8L;
        }
        if ((bits & 0x1L) == 0) {
          @Nullable String fooValue = instance.foo();
          if (fooValue != null) {
            foo(fooValue);
          }
          bits |= 0x1L;
        }
        if ((bits & 0x10L) == 0) {
          @Nullable ZonedDateTime updatedAtValue = instance.updatedAt();
          if (updatedAtValue != null) {
            updatedAt(updatedAtValue);
          }
          bits |= 0x10L;
        }
      }
      if (object instanceof Updateable) {
        Updateable instance = (Updateable) object;
        if ((bits & 0x10L) == 0) {
          @Nullable ZonedDateTime updatedAtValue = instance.updatedAt();
          if (updatedAtValue != null) {
            updatedAt(updatedAtValue);
          }
          bits |= 0x10L;
        }
      }
      if (object instanceof GlobalEntity) {
        GlobalEntity instance = (GlobalEntity) object;
        if ((bits & 0x2L) == 0) {
          @Nullable ZonedDateTime createdAtValue = instance.createdAt();
          if (createdAtValue != null) {
            createdAt(createdAtValue);
          }
          bits |= 0x2L;
        }
        if ((bits & 0x4L) == 0) {
          @Nullable ZonedDateTime deletedAtValue = instance.deletedAt();
          if (deletedAtValue != null) {
            deletedAt(deletedAtValue);
          }
          bits |= 0x4L;
        }
        if ((bits & 0x8L) == 0) {
          @Nullable UUID idValue = instance.id();
          if (idValue != null) {
            id(idValue);
          }
          bits |= 0x8L;
        }
        if ((bits & 0x1L) == 0) {
          @Nullable String fooValue = instance.foo();
          if (fooValue != null) {
            foo(fooValue);
          }
          bits |= 0x1L;
        }
        if ((bits & 0x10L) == 0) {
          @Nullable ZonedDateTime updatedAtValue = instance.updatedAt();
          if (updatedAtValue != null) {
            updatedAt(updatedAtValue);
          }
          bits |= 0x10L;
        }
      }
    }

    /**
     * Initializes the value for the {@link _GlobalEntity_Model#id() id} attribute.
     * @param id The value for id (can be {@code null})
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder id(@Nullable UUID id) {
      this.id = id;
      return this;
    }

    /**
     * Initializes the value for the {@link _GlobalEntity_Model#foo() foo} attribute.
     * @param foo The value for foo (can be {@code null})
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder foo(@Nullable String foo) {
      this.foo = foo;
      return this;
    }

    /**
     * Initializes the value for the {@link _GlobalEntity_Model#createdAt() createdAt} attribute.
     * @param createdAt The value for createdAt (can be {@code null})
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder createdAt(@Nullable ZonedDateTime createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    /**
     * Initializes the value for the {@link _GlobalEntity_Model#updatedAt() updatedAt} attribute.
     * @param updatedAt The value for updatedAt (can be {@code null})
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder updatedAt(@Nullable ZonedDateTime updatedAt) {
      this.updatedAt = updatedAt;
      return this;
    }

    /**
     * Initializes the value for the {@link _GlobalEntity_Model#deletedAt() deletedAt} attribute.
     * @param deletedAt The value for deletedAt (can be {@code null})
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder deletedAt(@Nullable ZonedDateTime deletedAt) {
      this.deletedAt = deletedAt;
      return this;
    }

    /**
     * Builds a new {@link _GlobalEntity _GlobalEntity}.
     * @return An immutable instance of GlobalEntity
     * @throws java.lang.IllegalStateException if any required attributes are missing
     */
    public _GlobalEntity build() {
      return new _GlobalEntity(id, foo, createdAt, updatedAt, deletedAt);
    }
  }
}
