package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.AuthFacts;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule._AuthFacts;

@Model
public interface TableFacts extends Facts {

  @Nonnull
  EntityFacts resource();

  @Nonnull
  default AuthFacts subject() {
    return _AuthFacts.builder().build();
  }

  static TableFacts from(
      @Nonnull final String db,
      @Nonnull final TableKey collection,
      @Nonnull final EntityName entityName
  ) {
    return _TableFacts.builder()
        .resource(
            _EntityFacts.builder()
                .db(db)
                .collection(collection)
                .entityName(entityName)
                .build()
        )
        .build();
  }

}
