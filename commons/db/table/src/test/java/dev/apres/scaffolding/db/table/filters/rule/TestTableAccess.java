package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rule.access.Group;
import dev.apres.scaffolding.rule.simple.TestAccessControl;

public interface TestTableAccess extends TestAccessControl<TableFacts>, TestTableFact {

  default <T> OnAllow<TableFacts> allow(
      @Nonnull final Group subject,
      @Nonnull final Class<T> resource,
      @Nonnull final Action action
  ) {

    return allow(
        useCase(subject, resource, action),
        tableFacts(subject, resource, action)
    );

  }

  default <T> OnDeny<TableFacts> deny(
      @Nonnull final Group subject,
      @Nonnull final Class<T> resource,
      @Nonnull final Action action
  ) {

    return deny(
        useCase(subject, resource, action),
        tableFacts(subject, resource, action)
    );

  }

  /**
   * Creates the human-readable name for the test.
   *
   * @param role The role.
   * @param entityClass The entity class.
   * @param <T> The entity class type.
   * @return The human-readable name for the test.
   */
  default <T> String useCase(@Nonnull final Group role, @Nonnull final Class<T> entityClass, @Nonnull final Action action) {
    return useCase(role, EntityName.fromClass(entityClass), action);
  }

  /**
   * Creates the human-readable name for the test.
   *
   * @param role The role.
   * @param entityClass The entity class.
   * @return The human-readable name for the test.
   */
  default String useCase(@Nonnull final Group role, @Nonnull final EntityName entityClass, @Nonnull final Action action) {
    return Messages.format("{} - {} - {}", role.group(), entityClass.name(), action.name());
  }

}
