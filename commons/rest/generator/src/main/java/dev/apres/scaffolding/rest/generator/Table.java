package dev.apres.scaffolding.rest.generator;

public @interface Table {

  /**
   * The name of the configured {@code DbConfig} that this data source should leverage.
   *
   * @return the name of the configured {@code DbConfig} that this data source should leverage.
   */
  String db();

  /**
   * The pattern matchers to use to select which entities to include in this {@link Table} {@link Source}.
   *
   * @return the pattern matchers to use to select which entities to include in this {@link Table} {@link Source}.
   */
  EntityPattern entities() default @EntityPattern();

  /**
   * The pattern matchers to use to select which operations to include in this {@link Table} {@link Source}.
   *
   * @return the pattern matchers to use to select which operations to include in this {@link Table} {@link Source}.
   */
  OperationsPattern operations() default @OperationsPattern();

  /**
   * A collection of pattern matching directives used to specify which entities to include in the current {@link Table} {@link Source}.
   */
  @interface EntityPattern {

    /**
     * Instructs the annotation processor to only match entities in the specified allow-list.
     *
     * @return the allow-list of entities.
     */
    String[] includeEntities() default {};

    /**
     * Instructs the annotation processor to not match entities in the specified deny-list.
     *
     * @return the deny-list of entities.
     */
    String[] excludeEntities() default {};

    /**
     * Instructs the annotation process to match all mutable entities in the API.
     *
     * @return the flag which controls if all mutable entities should be included.
     */
    boolean includeAll() default false;

  }

  /**
   * A collection of pattern matching directives used to specify which operations to include in the current {@link Table} {@link Source}.
   */
  @interface OperationsPattern {

    /**
     * Instructs the annotation processor to only match operations in the specified allow-list.
     *
     * @return the allow-list of operations.
     */
    Action[] includeOperations() default {};

    /**
     * Instructs the annotation processor to only match operations in the specified deny-list.
     *
     * @return the deny-list of operations.
     */
    Action[] excludeOperations() default {};

    /**
     * Instructs the annotation processor to match all operations.
     *
     * @return the flag which controls if all operations should be included.
     */
    boolean includeAll() default false;

    /**
     * Instructs the annotation processor to match all operations that mutate content ({@link Action#CREATE}, {@link Action#UPDATE},
     * {@link Action#DELETE}, {@link Action#UPSERT}).
     *
     * @return the flag which controls if all operations should be included.
     */
    boolean includeAllMutations() default false;

    /**
     * The pattern used to identify {@link Action#LIST} operations.
     *
     * @return the pattern used to identify {@link Action#LIST} operations.
     */
    String listPattern() default "list(.*)";

    /**
     * The pattern used to identify {@link Action#CREATE} operations.
     *
     * @return the pattern used to identify {@link Action#CREATE} operations.
     */
    String createPattern() default "create(.*)";

    /**
     * The pattern used to identify {@link Action#RETRIEVE} operations.
     *
     * @return the pattern used to identify {@link Action#RETRIEVE} operations.
     */
    String retrievePattern() default "retrieve(.*)";

    /**
     * The pattern used to identify {@link Action#UPDATE} operations.
     *
     * @return the pattern used to identify {@link Action#UPDATE} operations.
     */
    String updatePattern() default "update(.*)";

    /**
     * The pattern used to identify {@link Action#DELETE} operations.
     *
     * @return the pattern used to identify {@link Action#DELETE} operations.
     */
    String deletePattern() default "delete(.*)";

    /**
     * The pattern used to identify {@link Action#UPSERT} operations.
     *
     * @return the pattern used to identify {@link Action#UPSERT} operations.
     */
    String upsertPattern() default "upsert(.*)";

  }

}
