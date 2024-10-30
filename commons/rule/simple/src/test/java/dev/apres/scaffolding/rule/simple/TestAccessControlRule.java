package dev.apres.scaffolding.rule.simple;

import java.util.stream.Stream;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.AccessControlDecisions;

/**
 * A test harness for Access Control Simple Rules.
 *
 * @param <F> The type of facts the rule evaluates.
 */
public interface TestAccessControlRule<F extends Facts> extends
    TestSimpleRule<F, AccessControlDecision>,
    TestAccessControl<F>,
    TestRuleCoverage<F, AccessControlDecision> {

  @Override
  default Stream<OnFires<F, AccessControlDecision>> whenFires() {
    return Stream.concat(
        whenAllowed()
            .map(
                allow -> fires(
                    Messages.format("Allow - {}", allow.name()),
                    allow.facts(),
                    AccessControlDecisions.allow()
                )
            ),

        whenDenied()
            .map(
                allow -> fires(
                    Messages.format("Deny - {}", allow.name()),
                    allow.facts(),
                    AccessControlDecisions.deny()
                )
            )
    );
  }

}
