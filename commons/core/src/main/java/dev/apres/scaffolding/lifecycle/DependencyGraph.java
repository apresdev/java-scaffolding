package dev.apres.scaffolding.lifecycle;

import java.util.List;

import com.google.common.collect.Lists;

// simple topological sort inspired from https://www.geeksforgeeks.org/topological-sorting/
// there may be cycles or conflicted constraints
// we don't want to get too fancy, just respect as much as possible what the user asked for
/* default */ class DependencyGraph {

  // tracks the dependencies between nodes
  // each element in the list contains the list of elements it should run after
  private final List<List<Integer>> dependencies = Lists.newArrayList();

  private final int size;

  /* default */ DependencyGraph(int size) {
    super();
    this.size = size;
    for (int i = 0; i < size; i++) {
      dependencies.add(Lists.newArrayList());
    }
  }

  /* default */ void add(int before, int after) {
    dependencies.get(after).add(before);
  }

  /* default */ List<Integer> sort() {
    List<Integer> stack = Lists.newArrayList();
    boolean[] visited = new boolean[size];

    for (int i = 0; i < size; i++) {
      // if we haven't visited the element (didn't take part in any constraint yet), then sort it
      if (!visited[i]) {
        sort(i, visited, stack);
      }
    }

    return stack;
  }

  private void sort(int pos, boolean[] visited, List<Integer> stack) {
    // mark the node as visited, its position will be final
    visited[pos] = true;

    for (Integer dependency : dependencies.get(pos)) {
      // for each dependency not yet visited, order them
      // the dependencies should run before, so we need to add them to the stack first
      if (!visited[dependency]) {
        sort(dependency, visited, stack);
      }
    }

    stack.add(pos);
  }

}
