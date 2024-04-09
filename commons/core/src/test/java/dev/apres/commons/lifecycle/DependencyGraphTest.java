package dev.apres.scaffolding.lifecycle;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class DependencyGraphTest extends BaseTest {

  @Test
  void testNoDependency() throws Exception {
    DependencyGraph graph = new DependencyGraph(3);
    Truth.assertThat(graph.sort()).containsExactly(0, 1, 2);
  }

  @Test
  void testDependencyAlreadyOrdered() throws Exception {
    DependencyGraph graph = new DependencyGraph(3);
    graph.add(0, 1);
    graph.add(1, 2);
    Truth.assertThat(graph.sort()).containsExactly(0, 1, 2);
  }

  @Test
  void testDependencyReverseFromCurrentOrder() throws Exception {
    DependencyGraph graph = new DependencyGraph(3);
    graph.add(1, 0);
    graph.add(2, 1);
    Truth.assertThat(graph.sort()).containsExactly(2, 1, 0);
  }

  @Test
  void testMultipleDependenciesPerNode() throws Exception {
    DependencyGraph graph = new DependencyGraph(6);
    graph.add(5, 3);
    graph.add(5, 2);
    graph.add(4, 1);
    graph.add(4, 2);
    Truth.assertThat(graph.sort()).containsExactly(0, 4, 5, 1, 2, 3);
  }

  @Test
  void testConflictingDependency() throws Exception {
    DependencyGraph graph = new DependencyGraph(3);
    graph.add(1, 0);
    graph.add(0, 1);
    // we process 0 first, which has a dependency on 1, but 1 has a dependency on 0, which is already visited, so we preserve the original order
    Truth.assertThat(graph.sort()).containsExactly(0, 1, 2);
  }

}
