package dev.apres.scaffolding.rule.simple;

import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.test.TestHelper;

public interface TestSimpleRule<F extends Facts, D extends Decision> extends TestHelper {

  /**
   * Provides the rule to test.
   *
   * @return The rule to test.
   */
  @SuppressWarnings("unchecked")
  default Supplier<SimpleRule<F, D>> rule() throws NoSuchMethodException {
    final var tested = inferTestedClass();
    final var constructor = tested.getDeclaredConstructor();
    return () -> {
      try {
        constructor.setAccessible(true);
        return (SimpleRule<F, D>) constructor.newInstance();
      } catch (final InstantiationException | IllegalAccessException | InvocationTargetException e) {
        throw new RuntimeException(e);
      }
    };
  }

  /**
   * Returns the collection of test cases where the rule should fire.
   *
   * @return The collection of test cases where the rule should fire.
   */
  default Stream<OnFires<F, D>> whenFires() {
    return Stream.of();
  }

  /**
   * Returns the collection of test cases where the rule should not fire.
   *
   * @return The collection of test cases where the rule should not fire.
   */
  default Stream<OnNotFires<F>> whenDoesNotFires() {
    return Stream.of();
  }

  /**
   * Runs all test cases where the rule should fire.
   *
   * @return The collection of tests where the rule should fire.
   */
  @TestFactory
  default Stream<DynamicTest> testWhenFires() throws NoSuchMethodException {
    final var rule = rule().get();
    return whenFires()
        .map(
            testCase -> dynamicTest(
                testCase.name(),
                () -> {

                  Truth.assertThat(rule.when(testCase.facts()))
                      .isTrue();

                  Truth.assertThat(rule.then(testCase.facts()))
                      .isEqualTo(testCase.decisions());
                }
            )
        );
  }

  /**
   * Runs all test cases where the rule should not fire.
   *
   * @return The collection of tests where the rule should not fire.
   */
  @TestFactory
  default Stream<DynamicTest> testWhenDoesNotFires() throws NoSuchMethodException {
    final var rule = rule().get();
    return whenDoesNotFires()
        .map(
            testCase -> dynamicTest(
                testCase.name(),
                () -> {

                  Truth.assertThat(rule.when(testCase.facts()))
                      .isFalse();

                }
            )
        );
  }

  /**
   * Constructs a test case that causes the rule to fire.
   *
   * @param name The name of the rule.
   * @param facts The facts that should cause the rule to fire.
   * @param decisions The expected decisions produced by the rule.
   * @return An OnFires test case.
   */
  default OnFires<F, D> fires(@Nonnull final String name, @Nonnull final F facts, @Nonnull final D... decisions) {
    return _OnFires.<F, D>builder()
        .name(name)
        .facts(facts)
        .addAllDecisions(List.of(decisions))
        .build();
  }

  /**
   * Constructs a test case that causes the rule to not fire.
   *
   * @param name The name of the rule.
   * @param facts The facts that should not cause the rule to fire.
   * @return An OnNotFires test case.
   */
  default OnNotFires<F> doesNotFire(@Nonnull final String name, @Nonnull final F facts) {
    return _OnNotFires.<F>builder()
        .name(name)
        .facts(facts)
        .build();
  }

  /**
   * A test case that causes the rule to fire.
   *
   * @param <F> The type of facts.
   * @param <D> The type of rules.
   */
  @Model
  interface OnFires<F extends Facts, D extends Decision> {

    /**
     * The name of the test.
     *
     * @return The name of the test.
     */
    String name();

    /**
     * The facts that cause the rule to fire.
     *
     * @return The facts that cause the rule to fire.
     */
    F facts();

    /**
     * The expected decisions produced by the rule.
     *
     * @return The expected decisions produced by the rule.
     */
    List<D> decisions();

  }

  /**
   * A test case that causes the rule to not fire.
   *
   * @param <F> The type of facts.
   */
  @Model
  interface OnNotFires<F extends Facts> {

    /**
     * The name of the test.
     *
     * @return The name of the test.
     */
    String name();

    /**
     * The facts that cause the rule to not fire.
     *
     * @return The facts that cause the rule to not fire.
     */
    F facts();

  }

}
