package dev.apres.scaffolding.rest.generator.operation.matchers;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;

/**
 * A utility class used to build {@link PathOperationMatcher} instances.
 */
public final class PathOperationMatchers {

  /**
   * Hide the constructor of this utility class.
   */
  private PathOperationMatchers() {
    throw new AssertionError();
  }

  /**
   * A collector that can be used to collect a stream of {@link Action} into a {@link PathOperationMatcher}.
   *
   * @param index The operations index.
   * @param table The table annotation.
   * @return the ongoing builder
   */
  public static Collector<Action, Builder, PathOperationMatcher> toPathOperationMatcher(
      @Nonnull final OperationIndex index,
      @Nonnull final Table table,
      @Nonnull final Resolver resolver
  ) {
    return Collector.of(
        () -> PathOperationMatchers.builder(index, table, resolver),
        Builder::action,
        Builder::combine,
        Builder::build
    );
  }

  /**
   * Creates a new {@link PathOperationMatchers.Builder}.
   *
   * @param index The operations index.
   * @param table The table annotation.
   * @return the ongoing builder
   */
  @Nonnull
  public static Builder builder(
      @Nonnull final OperationIndex index,
      @Nonnull final Table table,
      @Nonnull final Resolver resolver
  ) {
    return new Builder(index, table, resolver);
  }

  /**
   * Creates a predicate that matches the entities that should be included in this source if and only if this source implements a {@link Table}.
   *
   * @param table The{@link Table} annotation to process.
   * @return a predicate that matches the entities that should be included in this source, or null if this source doesn't implement a {@link Table}
   */
  @Nullable
  public static Predicate<String> entityMatcher(@Nonnull final Table table) {
    final List<Predicate<String>> matchers = Lists.newArrayList();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Add a predicate that matches everything, if the includeAll directive is true.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (table.entities().includeAll()) {
      matchers.add(s -> true);
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Create a predicate that checks if the entity name is in the allow list, if an allow list is specified.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (table.entities().includeEntities().length > 0) {
      // First, ensure we have the proper case conventions.
      final var allowList = Arrays.stream(table.entities().includeEntities())
          .map(CaseFormats::toPascalCase)
          .toList();

      matchers.add(allowList::contains);
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Create a predicate that checks if the entity name is note in the deny list, if a deny list is specified.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (table.entities().excludeEntities().length > 0) {
      // First, ensure we have the proper case conventions.
      final var denyList = Arrays.stream(table.entities().excludeEntities())
          .map(CaseFormats::toPascalCase)
          .toList();

      matchers.add(((Predicate<String>) denyList::contains).negate());
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Return the final predicate.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    return switch (matchers.size()) {
      case 0 -> null;
      case 1 -> matchers.get(0);
      default -> matchers.stream().reduce(Predicate::and).orElse(x -> true);
    };
  }

  @Nonnull
  public static PathOperationMatcher pathOperationMatcher(
      @Nonnull final OperationIndex index, @Nonnull final Table table,
      @Nonnull final Resolver resolver
  ) {

    final Set<Action> actions = Sets.newHashSet();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // First, add all supported actions if includeAll is true.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (table.operations().includeAll()) {
      actions.addAll(allActions());
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Add all mutation actions if includeAllMutations is true
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (table.operations().includeAllMutations()) {
      actions.addAll(allMutations());
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Add all included actions if includeOperations is non-empty
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (table.operations().includeOperations().length > 0) {
      actions.addAll(Arrays.asList(table.operations().includeOperations()));
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Remove all excluded actions if excludeOperations is non-empty
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (table.operations().excludeOperations().length > 0) {
      if (actions.isEmpty()) {
        // This is the only directive specified, we will assume the user intends everything except ...
        actions.addAll(allActions());
      }
      Arrays.asList(table.operations().excludeOperations()).forEach(actions::remove);
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Build a PathOperationMatcher based on the action set.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    return actions.stream()
        .collect(
            toPathOperationMatcher(index, table, resolver)
        );
  }

  /**
   * Returns all table actions.
   *
   * @return all table actions.
   */
  private static Set<Action> allActions() {
    return Stream.of(Action.values())
        .filter(Action::isTableAction)
        .collect(Collectors.toSet());
  }

  /**
   * Returns all mutation actions.
   *
   * @return all mutation actions.
   */
  private static Set<Action> allMutations() {
    return Stream.of(Action.values())
        .filter(Action::isMutation)
        .collect(Collectors.toSet());
  }

  /**
   * The builder used to create {@link PathOperationMatcher} instances.
   */
  public static class Builder {

    /**
     * The list of registered matchers.
     */
    @Nonnull
    private final List<PathOperationMatcher> matchers = Lists.newArrayList();
    /**
     * The resolver used by the matchers to lookup "#/components" in the OpenAPI specification.
     */
    @Nonnull
    private final Resolver resolver;
    /**
     * The table annotation.
     */
    @Nonnull
    private final Table table;

    /**
     * Creates a new instance of a {@link PathOperationMatchers.Builder}..
     *
     * @param index The operations index.
     * @param table The table annotation.
     */
    private Builder(@Nonnull final OperationIndex index, @Nonnull final Table table, @Nonnull final Resolver resolver) {
      Check.notNull(index, "index");
      Check.notNull(table, "table");

      this.resolver = resolver;
      this.table = table;
    }

    /**
     * Adds a matcher that identifies "list" operations.
     *
     * @return the ongoing builder.
     */
    @Nonnull
    public Builder list() {
      matchers.add(new ListOperationResolver(this.resolver, table));
      return this;
    }

    /**
     * Adds a matcher that identifies "create" operations.
     *
     * @return the ongoing builder.
     */
    @Nonnull
    public Builder create() {
      matchers.add(new CreateOperationResolver(this.resolver, table));
      return this;
    }

    /**
     * Adds a matcher that identifies "retrieve" operations.
     *
     * @return the ongoing builder.
     */
    @Nonnull
    public Builder retrieve() {
      matchers.add(new RetrieveOperationResolver(this.resolver, table));
      return this;
    }

    /**
     * Adds a matcher that identifies "update" operations.
     *
     * @return the ongoing builder.
     */
    @Nonnull
    public Builder update() {
      matchers.add(new UpdateOperationResolver(this.resolver, table));
      return this;
    }

    /**
     * Adds a matcher that identifies "delete" operations.
     *
     * @return the ongoing builder.
     */
    @Nonnull
    public Builder delete() {
      matchers.add(new DeleteOperationResolver(this.resolver, table));
      return this;
    }

    /**
     * Adds a matcher that identifies "upsert" operations.
     *
     * @return the ongoing builder.
     */
    @Nonnull
    public Builder upsert() {
      matchers.add(new UpsertOperationResolver(this.resolver, table));
      return this;
    }

    /**
     * Adds a matcher that identifies the given {@link Action} operations.
     *
     * @param action the {@link Action} to match on.
     * @return the ongoing builder.
     * @throws UnsupportedOperationException if the {@link Action} is not supported.
     */
    @Nonnull
    public Builder action(@Nonnull final Action action) {
      Check.notNull(action, "action");

      return switch (action) {
        case CREATE -> create();
        case RETRIEVE -> retrieve();
        case UPDATE -> update();
        case DELETE -> delete();
        case UPSERT -> upsert();
        case LIST -> list();
        default -> throw new UnsupportedOperationException(
            Messages.format("unsupported action {}", action)
        );
      };
    }

    /**
     * Combines two builders together, useful for collecting streams.
     *
     * @param builder The builder to combine.
     * @return the combined builder
     */
    public Builder combine(@Nonnull final Builder builder) {
      Check.notNull(builder, "builder");

      this.matchers.addAll(builder.matchers);
      return this;
    }

    /**
     * Builds the {@link PathOperationMatcher} based on the callers selected matchers.
     *
     * @return the newly created {@link PathOperationMatcher}.
     * @throws IllegalArgumentException if no matchers were chosen.
     */
    @Nonnull
    public PathOperationMatcher build() {
      return switch (this.matchers.size()) {
        case 0 -> throw new IllegalStateException("no matchers specified");
        case 1 -> this.matchers.get(0);
        default -> new AnyOfOperationMatcher(this.matchers);
      };
    }

  }

}
