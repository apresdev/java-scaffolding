package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import org.immutables.value.Value;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.util.Check;

@Model
public interface EntityFacts extends Facts {

  @Nonnull
  String db();

  @Nonnull
  TableKey collection();

  @Nonnull
  EntityName entityName();

  @Value.Check
  default void validateDb() {
    Check.notEmpty(db(), "db");
  }

}
