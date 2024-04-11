package dev.apres.scaffolding.lifecycle;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.concurrent.TestExecutorService;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.test.BaseTest;

class TopologicalSortTerminatorTest extends BaseTest {

  private ToppologicalSortTerminator terminator;
  private List<Integer> terminated;

  @BeforeEach
  void beforeEach() throws Exception {
    terminator = new ToppologicalSortTerminator();
    terminated = Lists.newArrayList();
  }

  @AfterEach
  void afterEach() throws Exception {
    // check that it only runs once
    int size = terminated.size();
    terminator.run();
    Truth.assertThat(terminated.size()).isEqualTo(size);
  }

  @Test
  void testReverseOrderByPriority() throws Exception {
    Terminable service1 = new Service1(1);
    Terminable service2 = new Service1(2);
    Terminable service3 = new Service1(3);
    Terminable service4 = new Service1(4);
    Terminable service5 = new Service1(5);
    Terminable service6 = new Service1(6);
    terminator.register(service1);
    terminator.register(service2, Priority.LOW);
    terminator.register(service3, Priority.HIGH);
    terminator.register(service4, Priority.HIGH);
    terminator.register(service5);
    terminator.register(service6, Priority.LOW);

    // high first in reverse order: 4, 3
    // then normal: 5, 1
    // then low: 6, 2
    terminator.run();
    Truth.assertThat(terminated).containsExactly(4, 3, 5, 1, 6, 2).inOrder();
  }

  @Test
  void testOrderWithConstraints() throws Exception {
    Terminable service1 = new Service1(1);
    Terminable service2 = new Service2(2);
    Terminable service3 = new Service3(3);
    Terminable service4 = new Service4(4);
    Terminable service5 = new Service5(5);
    Terminable service6 = new Service6(6);
    terminator.register(service1);
    terminator.register(service2, Priority.LOW);
    terminator.register(service3, Priority.HIGH);
    terminator.register(service4, Priority.HIGH);
    terminator.registerAfter(service5, Service1.class);
    terminator.registerBefore(service6, Service5.class);

    terminator.run();
    Truth.assertThat(terminated).containsExactly(4, 3, 6, 1, 5, 2).inOrder();
  }

  @Test
  void testOrderWithConflictingConstraints() throws Exception {
    Terminable service1 = new Service1(1);
    Terminable service2 = new Service2(2);
    Terminable service3 = new Service3(3);
    terminator.registerBefore(service1, Service2.class, Service3.class);
    terminator.registerBefore(service2, Service1.class);
    terminator.registerBefore(service3, Service1.class);

    // reverse order will first give: 3, 2, 1
    // the topological sort will first process node3 from the reverse insertion order, which must run before node1
    // the topological sort will then process node1, which must run before node2
    // the topological sort will then process node2, which must run before node1
    // node1 is already being processed, so add node2, then 1, then 3
    terminator.run();
    Truth.assertThat(terminated).containsExactly(2, 1, 3).inOrder();
  }

  @Test
  void testConcurrency() throws Exception {
    TestExecutorService executor = new TestExecutorService();
    for (int i = 0; i < 20; i++) {
      int n = i;
      executor.submit(() -> terminator.register(new Service1(n)));
    }
    executor.waitForTasks(true);
    for (int i = 0; i < 5; i++) {
      executor.submit(terminator);
    }
    executor.waitForTasks(true);
    executor.shutdown();
    // order is uncertain, but there should be exactly 20 terminables invoked
    Truth.assertThat(terminated.size()).isEqualTo(20);
  }

  private class Service implements Terminable {

    private final int index;

    /* default */ Service(int index) {
      super();
      this.index = index;
    }

    @Override
    public void terminate() {
      terminated.add(index);
      if (index == 3) {
        throw new RuntimeException("error terminating");
      }
    }

    @Override
    public void register(@Nonnull Terminator terminator) {
      // no-op
    }

    /* default */ int index() {
      return index;
    }

  }

  private class Service1 extends Service {

    private Service1(int n) {
      super(n);
    }

  }

  private class Service2 extends Service {

    private Service2(int n) {
      super(n);
    }

  }

  private class Service3 extends Service {

    private Service3(int n) {
      super(n);
    }

  }

  private class Service4 extends Service {

    private Service4(int n) {
      super(n);
    }

  }

  private class Service5 extends Service {

    private Service5(int n) {
      super(n);
    }

  }

  private class Service6 extends Service {

    private Service6(int n) {
      super(n);
    }

  }

}
