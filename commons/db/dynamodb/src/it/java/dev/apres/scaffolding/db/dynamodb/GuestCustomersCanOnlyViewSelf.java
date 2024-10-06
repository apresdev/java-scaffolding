package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.db.table.filters.Expressions.attribute;
import static dev.apres.scaffolding.db.table.filters.Expressions.contains;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterRule;

public class GuestCustomersCanOnlyViewSelf extends TableFilterRule {

  @Override
  public boolean when(@Nonnull final TableFacts facts) {
    return hasGroup("guest", facts)
           && isEntity(TestComplex.class, facts);

  }

  @Override
  protected ConditionalExpression conditional(@Nonnull final TableFacts facts) {
    return contains(
        attribute("owners"),
        facts.subject().user()
    );
  }

}
