package dev.apres.scaffolding.rest.generator;

/**
 * The enumerate set of supported API actions.
 */
public enum Action {
  /**
   * Used when a {@link OpenApi.Implementation#JDBC} query operation is encountered.
   */
  QUERY(false, false),
  /**
   * Used when a {@link OpenApi.Implementation#TABLE} list operation is encountered.
   */
  LIST(true, false),
  /**
   * Used when a {@link OpenApi.Implementation#TABLE} create operation is encountered.
   */
  CREATE(true, true),
  /**
   * Used when a {@link OpenApi.Implementation#TABLE} retrieve operation is encountered.
   */
  RETRIEVE(true, false),
  /**
   * Used when a {@link OpenApi.Implementation#TABLE} update operation is encountered.
   */
  UPDATE(true, true),
  /**
   * Used when a {@link OpenApi.Implementation#TABLE} delete operation is encountered.
   */
  DELETE(true, true),
  /**
   * Used when a {@link OpenApi.Implementation#TABLE} upsert operation is encountered.
   */
  UPSERT(true, true);

  /**
   * Flag that marks the operation as a {@link OpenApi.Implementation#TABLE} action.
   */
  private final boolean tableAction;
  /**
   * Flag that marks the operation as a mutation operation.
   */
  private final boolean mutation;

  Action(final boolean tableAction, final boolean mutation) {
    this.tableAction = tableAction;
    this.mutation = mutation;
  }

  /**
   * Returns true if and only if the action is supported by the {@link OpenApi.Implementation#TABLE}.
   *
   * @return true if and only if the action is supported by the {@link OpenApi.Implementation#TABLE}.
   */
  public boolean isTableAction() {
    return this.tableAction;
  }

  /**
   * Returns true if and only if the action mutates server-side state.
   *
   * @return true if and only if the action mutates server-side state.
   */
  public boolean isMutation() {
    return this.mutation;
  }
}
