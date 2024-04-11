package dev.apres.scaffolding.lifecycle;

import java.util.List;

import com.google.common.collect.Lists;

import dev.apres.scaffolding.lifecycle.Terminator.Priority;

// wrapper around the priority and constraints requested for a terminable
/* default */ class TerminableRequest {
  private final Terminable terminable;
  private final Priority priority;
  private final List<Class<?>> before = Lists.newArrayList();
  private final List<Class<?>> after = Lists.newArrayList();

  // keeps track of the position of the terminable in the shutdown order used to build the dependency graph and do the topological sort
  private int order;

  /* default */ TerminableRequest(Terminable terminable, Priority priority) {
    super();
    this.terminable = terminable;
    this.priority = priority;
  }

  /* default */ void addBefore(List<Class<?>> before) {
    this.before.addAll(before);
  }

  /* default */ void addAfter(List<Class<?>> after) {
    this.after.addAll(after);
  }

  /* default */ void order(int order) {
    this.order = order;
  }

  /* default */ Terminable terminable() {
    return terminable;
  }

  /* default */ Priority priority() {
    return priority;
  }

  /* default */ List<Class<?>> before() {
    return List.copyOf(before);
  }

  /* default */ List<Class<?>> after() {
    return List.copyOf(after);
  }

  /* default */ int order() {
    return order;
  }

}
