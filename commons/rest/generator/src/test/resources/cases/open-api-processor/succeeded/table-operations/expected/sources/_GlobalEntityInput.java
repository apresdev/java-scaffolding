package dev.apres.scaffolding.rest.generator.test.models;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.MoreObjects;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.Var;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Objects;
import javax.annotation.CheckReturnValue;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import javax.annotation.concurrent.Immutable;
import javax.annotation.concurrent.NotThreadSafe;
import org.immutables.value.Generated;

/**
 * Immutable implementation of {@link _GlobalEntityInput_Model}.
 * <p>
 * Use the builder to create immutable instances:
 * {@code _GlobalEntityInput.builder()}.
 */
@Generated(from = "_GlobalEntityInput_Model", generator = "Immutables")
@SuppressWarnings({"all"})
@SuppressFBWarnings
@ParametersAreNonnullByDefault
@javax.annotation.processing.Generated("org.immutables.processor.ProxyProcessor")
@Immutable
@CheckReturnValue
@JsonIgnoreProperties(ignoreUnknown = true)
public final class _GlobalEntityInput
    extends dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Model {
  private final @Nullable String foo;
  @SuppressWarnings("Immutable")
  private transient int hashCode; // hashCode lazily computed

  private _GlobalEntityInput(@Nullable String foo) {
    this.foo = foo;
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
   * Copy the current immutable object by setting a value for the {@link _GlobalEntityInput_Model#foo() foo} attribute.
   * An equals check used to prevent copying of the same value by returning {@code this}.
   * @param value A new value for foo (can be {@code null})
   * @return A modified copy of the {@code this} object
   */
  public final _GlobalEntityInput withFoo(@Nullable String value) {
    if (Objects.equals(this.foo, value)) return this;
    return new _GlobalEntityInput(value);
  }

  /**
   * This instance is equal to all instances of {@code _GlobalEntityInput} that have equal attribute values.
   * @return {@code true} if {@code this} is equal to {@code another} instance
   */
  @Override
  public boolean equals(@Nullable Object another) {
    if (this == another) return true;
    return another instanceof _GlobalEntityInput
           && equalTo(0, (_GlobalEntityInput) another);
  }

  private boolean equalTo(int synthetic, _GlobalEntityInput another) {
    if (hashCode != 0 && another.hashCode != 0 && hashCode != another.hashCode) return false;
    return Objects.equals(foo, another.foo);
  }

  /**
   * Returns a lazily computed hash code from attributes: {@code foo}.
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
    h += (h << 5) + Objects.hashCode(foo);
    return h;
  }

  /**
   * Prints the immutable value {@code GlobalEntityInput} with attribute values.
   * @return A string representation of the value
   */
  @Override
  public String toString() {
    return MoreObjects.toStringHelper("GlobalEntityInput")
        .omitNullValues()
        .add("foo", foo)
        .toString();
  }

  /**
   * Utility type used to correctly read immutable object from JSON representation.
   * @deprecated Do not use this type directly, it exists only for the <em>Jackson</em>-binding infrastructure
   */
  @Generated(from = "_GlobalEntityInput_Model", generator = "Immutables")
  @Deprecated
  @SuppressWarnings("Immutable")
  @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.NONE)
  static final class Json extends dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Model {
    @Nullable String foo;
    @JsonProperty("foo")
    public void setFoo(@Nullable String foo) {
      this.foo = foo;
    }
    @Override
    public GlobalEntityInput withFoo(String foo) { throw new UnsupportedOperationException(); }
    @Override
    public String foo() { throw new UnsupportedOperationException(); }
  }

  /**
   * @param json A JSON-bindable data structure
   * @return An immutable value type
   * @deprecated Do not use this method directly, it exists only for the <em>Jackson</em>-binding infrastructure
   */
  @Deprecated
  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  static _GlobalEntityInput fromJson(Json json) {
    _GlobalEntityInput.Builder builder = _GlobalEntityInput.builder();
    if (json.foo != null) {
      builder.foo(json.foo);
    }
    return builder.build();
  }

  /**
   * Creates an immutable copy of a {@link _GlobalEntityInput_Model} value.
   * Uses accessors to get values to initialize the new immutable instance.
   * If an instance is already immutable, it is returned as is.
   * @param instance The instance to copy
   * @return A copied immutable GlobalEntityInput instance
   */
  public static _GlobalEntityInput copyOf(_GlobalEntityInput_Model instance) {
    if (instance instanceof _GlobalEntityInput) {
      return (_GlobalEntityInput) instance;
    }
    return _GlobalEntityInput.builder()
        .from(instance)
        .build();
  }

  /**
   * Creates a builder for {@link _GlobalEntityInput _GlobalEntityInput}.
   * <pre>
   * _GlobalEntityInput.builder()
   *    .foo(String | null) // nullable {@link _GlobalEntityInput_Model#foo() foo}
   *    .build();
   * </pre>
   * @return A new _GlobalEntityInput builder
   */
  public static _GlobalEntityInput.Builder builder() {
    return new _GlobalEntityInput.Builder();
  }

  /**
   * Builds instances of type {@link _GlobalEntityInput _GlobalEntityInput}.
   * Initialize attributes and then invoke the {@link #build()} method to create an
   * immutable instance.
   * <p><em>{@code Builder} is not thread-safe and generally should not be stored in a field or collection,
   * but instead used immediately to create instances.</em>
   */
  @Generated(from = "_GlobalEntityInput_Model", generator = "Immutables")
  @NotThreadSafe
  public static final class Builder {
    private @Nullable String foo;

    private Builder() {
    }

    /**
     * Fill a builder with attribute values from the provided {@code dev.apres.scaffolding.rest.generator.test.models.GlobalEntityInput} instance.
     * @param instance The instance from which to copy values
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder from(GlobalEntityInput instance) {
      Objects.requireNonNull(instance, "instance");
      from((short) 0, (Object) instance);
      return this;
    }

    /**
     * Fill a builder with attribute values from the provided {@code dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Model} instance.
     * @param instance The instance from which to copy values
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder from(dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Model instance) {
      Objects.requireNonNull(instance, "instance");
      from((short) 0, (Object) instance);
      return this;
    }

    private void from(short _unused, Object object) {
      @Var long bits = 0;
      if (object instanceof GlobalEntityInput) {
        GlobalEntityInput instance = (GlobalEntityInput) object;
        if ((bits & 0x1L) == 0) {
          @Nullable String fooValue = instance.foo();
          if (fooValue != null) {
            foo(fooValue);
          }
          bits |= 0x1L;
        }
      }
      if (object instanceof dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Model) {
        dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Model instance = (dev.apres.scaffolding.rest.generator.test.models._GlobalEntityInput_Model) object;
        if ((bits & 0x1L) == 0) {
          @Nullable String fooValue = instance.foo();
          if (fooValue != null) {
            foo(fooValue);
          }
          bits |= 0x1L;
        }
      }
    }

    /**
     * Initializes the value for the {@link _GlobalEntityInput_Model#foo() foo} attribute.
     * @param foo The value for foo (can be {@code null})
     * @return {@code this} builder for use in a chained invocation
     */
    @CanIgnoreReturnValue
    public final Builder foo(@Nullable String foo) {
      this.foo = foo;
      return this;
    }

    /**
     * Builds a new {@link _GlobalEntityInput _GlobalEntityInput}.
     * @return An immutable instance of GlobalEntityInput
     * @throws java.lang.IllegalStateException if any required attributes are missing
     */
    public _GlobalEntityInput build() {
      return new _GlobalEntityInput(foo);
    }
  }
}
