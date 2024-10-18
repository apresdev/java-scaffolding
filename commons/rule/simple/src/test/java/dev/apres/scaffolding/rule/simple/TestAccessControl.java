package dev.apres.scaffolding.rule.simple;

import java.util.stream.Stream;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.Facts;

/**
 * A test harness for Access Control Simple Rules.
 *
 * @param <F> The type of facts the rule evaluates.
 */
public interface TestAccessControl<F extends Facts> {

  /**
   * Provides the stream of test cases where the rule fires and returns a {@link dev.apres.scaffolding.rule.access.Effect#Allow} decision.
   *
   * @return the stream of test cases that allow access.
   */
  default Stream<OnAllow<F>> whenAllowed() {
    return Stream.of();
  }

  /**
   * Provides the stream of test cases where the rule fires and returns a {@link dev.apres.scaffolding.rule.access.Effect#Deny} decision.
   *
   * @return the stream of test cases that deny access.
   */
  default Stream<OnDeny<F>> whenDenied() {
    return Stream.of();
  }

  /**
   * Constructs an OnAllow test case.
   *
   * @param name The name of the test.
   * @param facts The facts that cause the rule to fire when an allow decision is produced.
   * @return An OnAllow test case.
   */
  default OnAllow<F> allow(@Nonnull final String name, @Nonnull final F facts) {
    return _OnAllow.<F>builder()
        .name(name)
        .facts(facts)
        .build();
  }

  /**
   * Constructs an OnDeny test case.
   *
   * @param name The name of the test.
   * @param facts The facts that cause the rule to fire when a deny decision is produced.
   * @return An OnDeny test case.
   */
  default OnDeny<F> deny(@Nonnull final String name, @Nonnull final F facts) {
    return _OnDeny.<F>builder()
        .name(name)
        .facts(facts)
        .build();
  }

  /**
   * A test case that causes an access control rule to fire with an {@link dev.apres.scaffolding.rule.access.Effect#Allow}.
   *
   * @param <F> The type of facts.
   */
  @Model
  interface OnAllow<F extends Facts> {

    /**
     * The name of the test.
     *
     * @return The name of the test.
     */
    String name();

    /**
     * The facts that cause the rule to fire when an allow decision is produced.
     *
     * @return The facts that cause the rule to fire when an allow decision is produced.
     */
    F facts();

  }

  /**
   * A test case that causes an access control rule to fire with an {@link dev.apres.scaffolding.rule.access.Effect#Deny}.
   *
   * @param <F> The type of facts.
   */
  @Model
  interface OnDeny<F extends Facts> {

    /**
     * The name of the test.
     *
     * @return The name of the test.
     */
    String name();

    /**
     * The facts that cause the rule to fire when a deny decision is produced.
     *
     * @return The facts that cause the rule to fire when a deny decision is produced.
     */
    F facts();

  }

}
