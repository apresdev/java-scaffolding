package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.rule._AuthFacts;
import dev.apres.scaffolding.rule.access.Group;

public interface TestTableFact extends TestActions {

  default <T> TableFacts tableFacts(
      @Nonnull final Group role,
      @Nonnull final Class<T> entityClass
  ) {

    return _TableFacts.builder()
        .subject(
            _AuthFacts.builder().group(role.group()).build()
        )
        .resource(
            _EntityFacts.builder()
                .entityName(EntityName.fromClass(entityClass))
                .collection(TableKey.parse("Tenant:Test"))
                .db("TestDb")
                .build()
        )
        .build();
  }

  default <T> TableFacts tableFacts(
      @Nonnull final Group role,
      @Nonnull final Class<T> entityClass,
      @Nonnull final Action action
  ) {

    return tableFacts(role, EntityName.fromClass(entityClass), action);
  }

  default <T> TableFacts tableFacts(
      @Nonnull final Group role,
      @Nonnull final EntityName entityName,
      @Nonnull final Action action
  ) {

    return _TableFacts.builder()
        .subject(
            _AuthFacts.builder().group(role.group()).build()
        )
        .resource(
            _EntityFacts.builder()
                .entityName(entityName)
                .collection(TableKey.parse("Tenant:Test"))
                .db("TestDb")
                .build()
        )
        .action(action)
        .build();
  }

}
