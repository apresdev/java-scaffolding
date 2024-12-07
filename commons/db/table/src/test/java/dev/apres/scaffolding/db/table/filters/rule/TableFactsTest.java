package dev.apres.scaffolding.db.table.filters.rule;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.test.BaseTest;

class TableFactsTest extends BaseTest {

  @Test
  void testReadActions() {
    Truth.assertThat(Action.List.isRead()).isTrue();
    Truth.assertThat(Action.Create.isRead()).isFalse();
    Truth.assertThat(Action.Retrieve.isRead()).isTrue();
    Truth.assertThat(Action.Update.isRead()).isFalse();
    Truth.assertThat(Action.Delete.isRead()).isFalse();
    Truth.assertThat(Action.Upsert.isRead()).isFalse();
  }

  @Test
  void testWriteActions() {
    Truth.assertThat(Action.List.isWrite()).isFalse();
    Truth.assertThat(Action.Create.isWrite()).isTrue();
    Truth.assertThat(Action.Retrieve.isWrite()).isFalse();
    Truth.assertThat(Action.Update.isWrite()).isTrue();
    Truth.assertThat(Action.Delete.isWrite()).isTrue();
    Truth.assertThat(Action.Upsert.isWrite()).isTrue();
  }

  @Test
  void testFrom() {
    final var db = "MyDatabase";
    final var collection = TableKey.parse("Parent:123");
    final var entityName = EntityName.fromClass(TableFactsTest.class);
    final var user = "art.vandelay";
    final var tenant = "testFrom";
    final var group = "RandomGroup";

    AuthContext.get().user(user);
    AuthContext.get().tenant(tenant);
    AuthContext.get().group(group);

    final var facts = TableFacts.from(db, collection, entityName);

    Truth.assertThat(facts).isNotNull();

    Truth.assertThat(facts.subject().user()).isEqualTo(user);
    Truth.assertThat(facts.subject().tenant()).isEqualTo(tenant);
    Truth.assertThat(facts.subject().group()).isEqualTo(group);

    Truth.assertThat(facts.resource().db()).isEqualTo(db);
    Truth.assertThat(facts.resource().collection()).isEqualTo(collection);
    Truth.assertThat(facts.resource().entityName()).isEqualTo(entityName);
  }

  @Test
  void testFromWithAction() {
    final var db = "MyDatabase";
    final var collection = TableKey.parse("Parent:ABC");
    final var entityName = EntityName.fromClass(TableFactsTest.class);
    final var user = "george.costanza";
    final var tenant = "testFrom";
    final var group = "RandomGroup";
    final var action = Action.Update;

    AuthContext.get().user(user);
    AuthContext.get().tenant(tenant);
    AuthContext.get().group(group);

    final var facts = TableFacts.from(db, collection, entityName, action);

    Truth.assertThat(facts).isNotNull();

    Truth.assertThat(facts.subject().user()).isEqualTo(user);
    Truth.assertThat(facts.subject().tenant()).isEqualTo(tenant);
    Truth.assertThat(facts.subject().group()).isEqualTo(group);

    Truth.assertThat(facts.resource().db()).isEqualTo(db);
    Truth.assertThat(facts.resource().collection()).isEqualTo(collection);
    Truth.assertThat(facts.resource().entityName()).isEqualTo(entityName);

    Truth.assertThat(facts.action()).isEqualTo(action);
  }

}
