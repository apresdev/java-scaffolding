package dev.apres.scaffolding.rule.access;

public final class AccessControlDecisions {

  private static final AccessControlDecision ALLOW = _AccessControlDecision.builder().effect(Effect.Allow).build();
  private static final AccessControlDecision DENY = _AccessControlDecision.builder().effect(Effect.Deny).build();

  /**
   * Hide the constructor of this utility class.
   */
  private AccessControlDecisions() {
    throw new AssertionError();
  }

  public static AccessControlDecision allow() {
    return ALLOW;
  }

  public static AccessControlDecision deny() {
    return DENY;
  }

}
