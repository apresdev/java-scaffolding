package dev.apres.scaffolding.lifecycle;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.log.LogAwareSingleton;

// terminator that will terminate registered services in the reverse order they have been registered, after applying the other priority constraints

/**
 * {@link Terminator} that will first order the {@link Terminable} in reverse order they were registered within each
 * {@link dev.apres.scaffolding.lifecycle.Terminator.Priority}. Then it will apply the constraints between them as best as it can, ignoring cycles.
 */
@Singleton
/* default */ class ToppologicalSortTerminator extends LogAwareSingleton implements Terminator {

  private final Object lock = new Object();
  private final Map<Terminable, TerminableRequest> requests = Maps.newLinkedHashMap();
  private final LazyReference<Null> shutdownHook;

  @Inject
  /* default */ ToppologicalSortTerminator() {
    super();
    shutdownHook = LazyReference.operation(() -> new Hook().terminate());
  }

  @Override
  public void register(@Nonnull Terminable terminable, @Nonnull Priority priority) {
    register(terminable, priority, List.of(), List.of());
  }

  @Override
  public void registerBefore(@Nonnull Terminable terminable, Class<?>... after) {
    register(terminable, Priority.NORMAL, List.of(), List.of(after));
  }

  @Override
  public void registerAfter(@Nonnull Terminable terminable, Class<?>... before) {
    register(terminable, Priority.NORMAL, List.of(before), List.of());
  }

  @Override
  public void run() {
    if (shutdownHook.computed()) {
      log().error("Terminator has already been invoked");
    }
    // won't run again anyway
    shutdownHook.get();
  }

  private void register(@Nonnull Terminable terminable, @Nonnull Priority priority, @Nonnull List<Class<?>> before, @Nonnull List<Class<?>> after) {
    synchronized (lock) {
      requests.compute(terminable, (key, value) -> update(value, terminable, priority, before, after));
    }
  }

  private TerminableRequest update(TerminableRequest request, Terminable terminable, Priority priority, List<Class<?>> before, List<Class<?>> after) {
    TerminableRequest updated = request;
    if (request == null) {
      updated = new TerminableRequest(terminable, priority);
    }
    updated.addBefore(before);
    updated.addAfter(after);
    return updated;
  }

  @SuppressWarnings("PMD.ForLoopCanBeForeach") // it can't! need the index to set the order
  private Iterable<Terminable> sort() {
    // first sort by priority
    List<TerminableRequest> sorted = sortByPriority();

    // assign current index to each request
    for (int i = 0; i < sorted.size(); i++) {
      sorted.get(i).order(i);
    }

    // then create a graph to represent the dependencies
    DependencyGraph graph = new DependencyGraph(sorted.size());
    for (TerminableRequest request : sorted) {
      int order = request.order();
      addDependencies(request.before(), dependency -> graph.add(dependency, order));
      addDependencies(request.after(), dependency -> graph.add(order, dependency));
    }

    // sort the graph and create the final order in which the terminables need to be shut down
    ImmutableList.Builder<Terminable> topologicalSort = ImmutableList.builder();
    for (Integer i : graph.sort()) {
      topologicalSort.add(sorted.get(i).terminable());
    }
    return topologicalSort.build();
  }

  private List<TerminableRequest> sortByPriority() {
    Map<Priority, List<TerminableRequest>> byPriority = Maps.newEnumMap(Priority.class);
    for (Priority priority : Priority.values()) {
      byPriority.put(priority, Lists.newArrayList());
    }
    for (TerminableRequest request : requests.values()) {
      byPriority.get(request.priority()).add(request);
    }

    List<TerminableRequest> sorted = Lists.newArrayListWithExpectedSize(requests.size());
    for (List<TerminableRequest> value : byPriority.values()) {
      sorted.addAll(value);
    }
    // reverse the list to get last high priority first and first low priority last
    return Lists.reverse(sorted);
  }

  private void addDependencies(Iterable<Class<?>> dependencies, Consumer<? super Integer> match) {
    for (Class<?> dependency : dependencies) {
      for (TerminableRequest other : requests.values()) {
        if (dependency.isAssignableFrom(other.terminable().getClass())) {
          match.accept(other.order());
        }
      }
    }
  }

  private class Hook {

    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    /* default */ void terminate() {
      for (Terminable terminable : sort()) {
        log().debug("Terminating {}", terminable);
        try {
          terminable.terminate();
        } catch (RuntimeException e) {
          log().error("Error terminating {}", terminable, e);
        }
      }
    }

  }

}
