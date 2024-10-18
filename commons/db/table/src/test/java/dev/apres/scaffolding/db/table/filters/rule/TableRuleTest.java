package dev.apres.scaffolding.db.table.filters.rule;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.access.Group;
import dev.apres.scaffolding.test.BaseTest;

class TableRuleTest extends BaseTest implements TestTableFact {

  private static final Group userGroup = () -> "users";
  private static final Group managerGroup = () -> "manager";
  private static final Group adminGroup = () -> "admin";

  @Test
  void testHasGroup() {
    final var rule = new GroupRule(userGroup.group());

    Truth.assertThat(rule.when(tableFacts(userGroup, TableRuleTest.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(managerGroup, TableRuleTest.class))).isFalse();
    Truth.assertThat(rule.when(tableFacts(adminGroup, TableRuleTest.class))).isFalse();
  }

  @Test
  void testHasGroups() {
    final var rule = new GroupsRule(userGroup.group(), managerGroup.group());

    Truth.assertThat(rule.when(tableFacts(userGroup, TableRuleTest.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(managerGroup, TableRuleTest.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(adminGroup, TableRuleTest.class))).isFalse();
  }

  @Test
  void testIsEntity() {
    final var rule = new EntityRule<>(String.class);

    Truth.assertThat(rule.when(tableFacts(userGroup, String.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(userGroup, Number.class))).isFalse();
    Truth.assertThat(rule.when(tableFacts(userGroup, Object.class))).isFalse();
  }

  @Test
  void testIsEntityClasses() {
    final var rule = new EntityClassesRule();

    Truth.assertThat(rule.when(tableFacts(userGroup, String.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(userGroup, Number.class))).isFalse();
    Truth.assertThat(rule.when(tableFacts(userGroup, Object.class))).isTrue();
  }

  @Test
  void testIsEntityNameStrings() {
    final var rule = new EntityNameStringsRule();

    Truth.assertThat(rule.when(tableFacts(userGroup, String.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(userGroup, Number.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(userGroup, Object.class))).isFalse();
  }

  @Test
  void testIsEntityNames() {
    final var rule = new EntityNamesRule();

    Truth.assertThat(rule.when(tableFacts(userGroup, String.class))).isFalse();
    Truth.assertThat(rule.when(tableFacts(userGroup, Number.class))).isTrue();
    Truth.assertThat(rule.when(tableFacts(userGroup, Object.class))).isTrue();
  }

  @ParameterizedTest
  @EnumSource(Action.class)
  void testReadable(@Nonnull final Action action) {
    final var rule = new ReadableRule();
    Truth.assertThat(rule.when(tableFacts(userGroup, String.class, action))).isEqualTo(action.isRead());
  }

  @ParameterizedTest
  @EnumSource(Action.class)
  void testWriteable(@Nonnull final Action action) {
    final var rule = new WriteableRule();
    Truth.assertThat(rule.when(tableFacts(userGroup, String.class, action))).isEqualTo(action.isWrite());
  }

  static class GroupRule extends TableRule<Decision> {

    @Nullable
    private final String group;

    GroupRule(@Nullable final String group) {
      super();
      this.group = group;
    }

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return hasGroup(facts, group);
    }

    @Nonnull
    @Override
    public List<Decision> then(@Nonnull final TableFacts facts) {
      return List.of();
    }

  }

  abstract static class MyTestRule extends TableRule<Decision> {

    @Nonnull
    @Override
    public List<Decision> then(@Nonnull final TableFacts facts) {
      return List.of();
    }

  }

  static class GroupsRule extends MyTestRule {

    @Nonnull
    private final List<String> groups;

    GroupsRule(@Nonnull final String... groups) {
      super();
      this.groups = List.of(groups);
    }

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return hasGroup(facts, groups);
    }

  }

  static class EntityRule<T> extends MyTestRule {

    @Nullable
    private final Class<T> entityClass;

    EntityRule(@Nullable final Class<T> entityClass) {
      super();
      this.entityClass = entityClass;
    }

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return isEntity(facts, entityClass);
    }

  }

  static class EntityClassesRule extends MyTestRule {

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return isEntity(facts, String.class, Object.class);
    }

  }

  static class EntityNameStringsRule extends MyTestRule {

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return isEntity(facts, "String", "Number");
    }

  }

  static class EntityNamesRule extends MyTestRule {

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return isEntity(facts, EntityName.of("Number"), EntityName.of("Object"));
    }

  }

  static class ReadableRule extends MyTestRule {

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return isRead(facts);
    }

  }

  static class WriteableRule extends MyTestRule {

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return isWrite(facts);
    }

  }

}
