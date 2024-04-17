package dev.apres.scaffolding.type;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import org.immutables.value.Value;
import org.immutables.value.Value.Immutable;

import dev.apres.scaffolding.immutable.ModelStyle;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Loop;

/**
 * Wrapper around a Java Class and its potential type parameters.
 *
 * <p>There is no good or convenient way in the JDK to express a parameterized type at runtime because of type erasure. The type of parameters is
 * only checked at compile time, and not available at runtime. However, there are cases where it is important to know at runtime the class parameter
 * types. This provides simple structure to keep track of it. For instance {@code Map<String, Object>} can be expressed with
 * {@code TypeWrapper.of(Map.class, String.class, Object.class)}.
 *
 * <p>It is also possible to express nested parameterized types, for instance {@code Map<String, List<String>>}:
 * <pre>
 *   TypeWrapper.builder(Map.class)
 *     .addParameter(String.class)
 *     .addParameter(TypeWrapper.of(List.class, String.class))
 *     .build()
 * </pre>
 */
@Immutable
@ModelStyle
public abstract class TypeWrapper {

  private static final Joiner PRETTY_JOIN = Joiner.on(", ");

  /**
   * The parameterized class.
   *
   * @return the parameterize type
   */
  @Nonnull
  public abstract Class<?> baseType();

  /**
   * The type of the parameters expressed as a nested {@link TypeWrapper} to support nested parameterized types.
   *
   * @return the parameter types
   */
  @Nonnull
  public abstract List<TypeWrapper> parameterTypes();

  @Override
  public String toString() {
    if (parameterTypes().isEmpty()) {
      return baseType().getCanonicalName();
    }
    return Messages.format("{}<{}>", baseType(), PRETTY_JOIN.join(parameterTypes()));
  }

  @Value.Check
    /* default */ void validate() {
    Class<?> baseType = baseType();
    if (Object.class.equals(baseType)) {
      expectParameters(0);
    } else if (Map.class.isAssignableFrom(baseType)) {
      expectParameters(2);
    } else if (Iterable.class.isAssignableFrom(baseType)) {
      expectParameters(1);
    }
  }

  private void expectParameters(int expected) {
    Check.that(parameterTypes().size() == expected)
        .otherwise(() -> SimpleMessage.of(
            "Invalid number of parameters for {}, expecting {}, got {}",
            baseType(),
            expected,
            parameterTypes().size()
        ));
  }

  /**
   * An empty, or unknown type, expressed simply as an {@link Object}.
   *
   * @return an empty type
   */
  @Nonnull
  public static TypeWrapper empty() {
    return _TypeWrapper.builder().baseType(Object.class).build();
  }

  /**
   * Creates a simple type.
   *
   * @param baseType the type
   * @return the type wrapper representing the parameterized type
   */
  @Nonnull
  public static TypeWrapper of(@Nonnull Type baseType) {
    assertClass(baseType);
    return _TypeWrapper
        .builder()
        .baseType((Class<?>) baseType)
        .build();
  }

  /**
   * Creates a simple parameterized type with simple parameters.
   *
   * @param baseType the parameterized type
   * @param parameters the parameter types
   * @return the type wrapper representing the parameterized type
   */
  @Nonnull
  public static TypeWrapper of(@Nonnull Class<?> baseType, Class<?>... parameters) {
    return _TypeWrapper
        .builder()
        .baseType(baseType)
        .addAllParameterTypes(Loop.map(parameters, TypeWrapper::of))
        .build();
  }

  /**
   * Provides a builder to build complex parameterized types with nested parameterized parameters.
   *
   * @param baseType the top-level parameterized type
   * @return the builder
   */
  @Nonnull
  public static TypeWrapperBuilder builder(@Nonnull Class<?> baseType) {
    return new TypeWrapperBuilder(baseType);
  }

  @Nonnull
  public static TypeWrapperBuilder builder(@Nonnull Type baseType) {
    assertClass(baseType);
    return builder((Class<?>) baseType);
  }

  private static void assertClass(Type type) {
    Check.that(type instanceof Class<?>)
        .otherwise(() -> SimpleMessage.of("Invalid java type: {}, only java.lang.Class is supported", type));
  }

  public static class TypeWrapperBuilder {

    private final ImmutableList.Builder<TypeWrapper> parameters = ImmutableList.builder();
    private final Class<?> baseType;

    /* default */ TypeWrapperBuilder(@Nonnull Class<?> baseType) {
      super();
      this.baseType = baseType;
    }

    /**
     * Adds a simple parameter.
     *
     * @param parameter the parameter type
     * @return the updated builder
     */
    @Nonnull
    @CanIgnoreReturnValue
    public TypeWrapperBuilder addParameter(@Nonnull Class<?> parameter) {
      return addParameter(of(parameter));
    }

    /**
     * Adds a nested parameterized type as a parameter.
     *
     * @param parameter the parameter type
     * @return the updated builder
     */
    @Nonnull
    @CanIgnoreReturnValue
    public TypeWrapperBuilder addParameter(@Nonnull TypeWrapper parameter) {
      parameters.add(parameter);
      return this;
    }

    /**
     * Builds the type wrapper with the parameters added through the builder.
     *
     * @return the type wrapper
     */
    @Nonnull
    public TypeWrapper build() {
      return _TypeWrapper.builder().baseType(baseType).parameterTypes(parameters.build()).build();
    }

  }

}
