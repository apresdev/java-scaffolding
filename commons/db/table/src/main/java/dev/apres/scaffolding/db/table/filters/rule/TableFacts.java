package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.AuthFacts;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule._AuthFacts;

@Model
public interface TableFacts extends Facts {

  /**
   * The event types.
   */
  enum Action {
    /** An item was created. */
    List(true, false),
    /** An item was created. */
    Create(false, true),
    /** An item was updated. */
    Retrieve(true, false),
    /** An item was updated. */
    Update(false, true),
    /** An item was deleted. */
    Delete(false, true),
    /** An item was deleted. */
    Upsert(false, true);

    private final boolean isRead;
    private final boolean isWrite;

    Action(final boolean isRead, final boolean isWrite) {
      this.isRead = isRead;
      this.isWrite = isWrite;
    }

    public boolean isRead() {
      return isRead;
    }

    public boolean isWrite() {
      return isWrite;
    }
  }

  @Nullable
  Action action();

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

  static TableFacts from(
      @Nonnull final String db,
      @Nonnull final TableKey collection,
      @Nonnull final EntityName entityName,
      @Nonnull final Action action
  ) {
    return _TableFacts.builder()
        .resource(
            _EntityFacts.builder()
                .db(db)
                .collection(collection)
                .entityName(entityName)
                .build()
        )
        .action(action)
        .build();
  }

}
