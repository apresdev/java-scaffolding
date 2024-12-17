package dev.apres.scaffolding.db.dynamodb.filters;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.util.Check;

/**
 * A utility class for working with AttributeValues.
 */
public final class AttributeValues {

  /**
   * The static logger for the class.
   */
  private static final Logger LOG = LoggerFactory.getLogger(AttributeValues.class);

  /** Hide the constructor of this utility class. */
  private AttributeValues() {
    throw new AssertionError();
  }

  /**
   * Returns true if the item contains at least one item that matches the given path.
   *
   * @param path The path to match on.
   * @param item The item value holder to redact.
   * @return true if the item contains at least one item that matches the given path, false otherwise.
   */
  public static boolean contains(@Nonnull final String path, @Nonnull final Map<String, AttributeValue> item) {

    Check.notEmpty(path, "path");
    Check.notEmpty(item, "item");

    return mapContains(PathResolver.compile(path), item);
  }

  /**
   * Removes all attribute values from an item which match the given path.
   *
   * @param path The path to match on.
   * @param item The item value holder to redact.
   * @return The redacted item.
   */
  public static Map<String, AttributeValue> redact(@Nonnull final String path, @Nonnull final Map<String, AttributeValue> item) {

    Check.notEmpty(path, "path");
    Check.notEmpty(item, "item");

    return removeFromMap(PathResolver.compile(path), item);
  }

  private static AttributeValue removeFromAttributeValue(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final AttributeValue item
  ) {

    if (item.hasM()) {
      return AttributeValue.builder()
          .m(removeFromMap(pathResolver, item.m()))
          .build();
    }

    if (item.hasL()) {
      return AttributeValue.builder()
          .l(removeFromList(pathResolver, item.l()))
          .build();
    }

    if (item.hasNs()) {
      return AttributeValue.builder()
          .ns(removeFromNumberSet(pathResolver, item.ns()))
          .build();
    }

    LOG.atWarn().setMessage("cannot nest inside " + item).log();

    return item;
  }

  private static Map<String, AttributeValue> removeFromMap(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final Map<String, AttributeValue> item
  ) {

    // Grab the next token
    final var token = pathResolver.peek();

    // Determine if this is the terminal token.
    if (!pathResolver.hasNext()) {

      // If so, then remove all entries from the map that match the current token.
      return item.entrySet().stream()
          .filter(e -> !token.test(e.getKey()))
          .collect(
              ImmutableMap.toImmutableMap(Entry::getKey, Entry::getValue)
          );
    }

    // Otherwise, recurse into the map.
    final var builder = ImmutableMap.<String, AttributeValue>builder();
    for (var entry : item.entrySet()) {

      // For each entry that matches the token
      if (token.test(entry.getKey())) {
        // Apply the removal logic.
        builder.put(entry.getKey(), removeFromAttributeValue(pathResolver.next(), entry.getValue()));
      } else {
        // Otherwise, preserve the map entry.
        builder.put(entry.getKey(), entry.getValue());
      }
    }

    return builder.build();
  }

  private static List<AttributeValue> removeFromList(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final List<AttributeValue> item
  ) {

    // Grab the next token
    final var token = pathResolver.peek();

    // Determine if this is the terminal token.
    if (!pathResolver.hasNext()) {

      final var builder = ImmutableList.<AttributeValue>builder();
      for (var i = 0; i < item.size(); i++) {
        final var index = Integer.toString(i);
        if (token.test(index)) {
          continue;
        }

        builder.add(item.get(i));
      }

      return builder.build();
    }

    final var builder = ImmutableList.<AttributeValue>builder();
    for (var i = 0; i < item.size(); i++) {
      final var index = Integer.toString(i);

      if (token.test(index)) {
        builder.add(removeFromAttributeValue(pathResolver.next(), item.get(i)));
      } else {
        builder.add(item.get(i));
      }
    }

    return builder.build();

  }

  private static List<String> removeFromNumberSet(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final List<String> item
  ) {

    if (pathResolver.hasNext()) {
      LOG.atWarn().setMessage("cannot nest inside " + item).log();
      return item;
    }

    // Grab the next token
    final var token = pathResolver.peek();

    final var builder = ImmutableList.<String>builder();
    for (var i = 0; i < item.size(); i++) {
      final var index = Integer.toString(i);
      if (token.test(index)) {
        continue;
      }

      builder.add(item.get(i));
    }

    return builder.build();

  }

  private static boolean attributeValueContains(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final AttributeValue item
  ) {

    if (item.hasM()) {
      return mapContains(pathResolver, item.m());
    }

    if (item.hasL()) {
      return listContains(pathResolver, item.l());
    }

    if (item.hasNs()) {
      return numberSetContains(pathResolver, item.ns());
    }

    return false;
  }

  private static boolean mapContains(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final Map<String, AttributeValue> item
  ) {

    // Grab the next token
    final var token = pathResolver.peek();

    // Determine if this is the terminal token.
    if (!pathResolver.hasNext()) {
      // If so, then check to see if the map contains any key that matches the token.
      return item.entrySet().stream()
          .anyMatch(e -> token.test(e.getKey()) && !Boolean.TRUE.equals(e.getValue().nul()));
    }

    // Otherwise, recurse into the map.
    for (var entry : item.entrySet()) {

      // For each entry that matches the token
      if (token.test(entry.getKey()) && attributeValueContains(pathResolver.next(), entry.getValue())) {
        return true;
      }
    }

    return false;
  }

  private static boolean listContains(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final List<AttributeValue> item
  ) {

    // Grab the next token
    final var token = pathResolver.peek();

    // Determine if this is the terminal token.
    if (!pathResolver.hasNext()) {

      for (var i = 0; i < item.size(); i++) {
        final var index = Integer.toString(i);
        if (token.test(index) && !Boolean.TRUE.equals(item.get(i).nul())) {
          return true;
        }
      }

      return false;
    }

    for (var i = 0; i < item.size(); i++) {
      final var index = Integer.toString(i);

      if (token.test(index) && attributeValueContains(pathResolver.next(), item.get(i))) {
        return true;
      }
    }

    return false;

  }

  private static boolean numberSetContains(
      @Nonnull final PathResolver pathResolver,
      @Nonnull final List<String> item
  ) {

    if (pathResolver.hasNext()) {
      LOG.atWarn().setMessage("cannot nest inside " + item).log();
      return false;
    }

    // Grab the next token
    final var token = pathResolver.peek();

    for (var i = 0; i < item.size(); i++) {
      final var index = Integer.toString(i);
      if (token.test(index)) {
        return true;
      }
    }

    return false;

  }

}
