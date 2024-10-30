package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.rule.access.Group;
import dev.apres.scaffolding.rule.simple.TestAccessControlRule;

public interface TestTableAccessRule extends TestAccessControlRule<TableFacts>, TestTableAccess {

  default <T> OnNotFires<TableFacts> doesNotFire(
      @Nonnull final Group subject,
      @Nonnull final Class<T> resource,
      @Nonnull final Action action
  ) {
    return doesNotFire(subject, EntityName.fromClass(resource), action);
  }

  default OnNotFires<TableFacts> doesNotFire(
      @Nonnull final Group subject,
      @Nonnull final EntityName resource,
      @Nonnull final Action action
  ) {

    return doesNotFire(
        useCase(subject, resource, action),
        tableFacts(subject, resource, action)
    );

  }

}
