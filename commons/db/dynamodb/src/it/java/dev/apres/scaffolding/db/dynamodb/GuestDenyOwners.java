package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision.deny;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessRule;

public class GuestDenyOwners extends TableFieldAccessRule {

  @Override
  public boolean when(@Nonnull final TableFacts facts) {
    return hasGroup(facts, "guest")
           && isEntity(facts, TestComplex.class);
  }

  @Override
  protected TableFieldAccessDecision decision(@Nonnull final TableFacts facts) {
    return deny("owners");
  }

}
