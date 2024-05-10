package dev.apres.scaffolding.property;

import java.util.List;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/**
 * Wrapper around a nested property name using {@code .} (dot) as the default separator.
 */
public final class Property {

  /* default */ static final char DEFAULT_SEPARATOR = '.';

  private final String name;
  private final char separator;
  private final List<String> parts;

  /**
   * Creates a new property with the given name, using the default separator.
   *
   * @param name the name of the property
   */
  public Property(@Nonnull String name) {
    this(name, DEFAULT_SEPARATOR);
  }

  /**
   * Creates a new property with the given name, using the provided separator.
   *
   * @param name the name of the property
   * @param separator the part separator
   */
  public Property(@Nonnull String name, char separator) {
    this(name, separator, split(name, separator));
  }

  /**
   * Creates a new property with the given name parts, using the default separator.
   *
   * @param parts the parts of the property name
   */
  public Property(@Nonnull List<String> parts) {
    this(parts, DEFAULT_SEPARATOR);
  }

  /**
   * Creates a new property with the given name parts, using the provided separator.
   *
   * @param parts the parts of the property name
   * @param separator the part separator
   */
  public Property(@Nonnull List<String> parts, char separator) {
    this(Joiner.on(separator).join(parts), separator, parts);
  }

  private Property(String name, char separator, List<String> parts) {
    super();
    Check.that(!parts.isEmpty())
        .otherwise(() -> SimpleMessage.of("Property name should not be empty"));
    this.name = name;
    this.parts = parts;
    this.separator = separator;
  }

  /**
   * The property name.
   */
  @Nonnull
  public String name() {
    return name;
  }

  /**
   * The name of the first part (top level).
   */
  @Nonnull
  public String topLevelName() {
    return parts.get(0);
  }

  /**
   * The property representing the next property name (removing the top level name), or {@code null} if this property is a top-level property.
   */
  @Nullable
  public Property child() {
    if (isTopLevel()) {
      return null;
    }
    return new Property(parts.subList(1, parts.size()), separator);
  }

  /**
   * The property representing the parent property name (removing the last name), or {@code null} if this property is a top-level property.
   */
  @Nullable
  public Property parent() {
    if (isTopLevel()) {
      return null;
    }
    return new Property(parts.subList(0, parts.size() - 1), separator);
  }

  /**
   * Creates a new nested property under this parent property.
   */
  @Nonnull
  public Property nest(@Nonnull String child) {
    return new Property(
        ImmutableList.<String>builder()
            .addAll(parts)
            .addAll(split(child, separator))
            .build(),
        separator
    );
  }

  /**
   * Whether the property is a top-level property or not.
   */
  public boolean isTopLevel() {
    return parts.size() == 1;
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, separator);
  }

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof Property property) {
      return Objects.equals(name, property.name()) && separator == property.separator;
    }
    return false;
  }

  @Override
  public String toString() {
    return name;
  }

  private static List<String> split(String name, char separator) {
    return Splitter.on(separator).splitToList(name);
  }

}
