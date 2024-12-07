package dev.apres.scaffolding.db.table.filters.rule;

import java.util.stream.Stream;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;

public interface TestActions {
  default Stream<Action> allActions() {
    return Stream.of(Action.values());
  }

  default Stream<Action> allReadActions() {
    return allActions().filter(Action::isRead);
  }

  default Stream<Action> allWriteActions() {
    return allActions().filter(Action::isWrite);
  }
}
