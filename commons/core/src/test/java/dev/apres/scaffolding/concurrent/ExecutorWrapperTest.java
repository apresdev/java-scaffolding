package dev.apres.scaffolding.concurrent;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.Futures.FutureCombiner;
import com.google.common.util.concurrent.ListenableFuture;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class ExecutorWrapperTest extends BaseTest {

  @Test
  void testExecutor() throws Exception {
    ExecutorWrapper executor = new ExecutorWrapper();
    List<Integer> tasks = Lists.newCopyOnWriteArrayList();
    executor.submit(() -> tasks.add(1));
    executor.submit(() -> tasks.add(2));
    executor.submit(() -> tasks.add(3));
    executor.submit(() -> {
      tasks.add(4);
    });
    executor.shutdown();
    Truth.assertThat(tasks).containsExactly(1, 2, 3, 4);
  }

  @Test
  void testExecutorOneTaskFails() throws Exception {
    ExecutorWrapper executor = new ExecutorWrapper();
    List<Integer> tasks = Lists.newCopyOnWriteArrayList();
    executor.submit(() -> tasks.add(1));
    executor.submit(() -> {
      throw new RuntimeException("error");
    });
    executor.submit(() -> tasks.add(3));
    ConcurrentException ex = Assertions.assertThrows(ConcurrentException.class, executor::shutdown);
    Truth.assertThat(ex)
        .hasMessageThat()
        .contains("Error shutting down executor");
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(ExecutionException.class);
    Truth.assertThat(ex)
        .hasCauseThat()
        .hasCauseThat()
        .isInstanceOf(RuntimeException.class);
  }

  @Test
  void testExecutorIsShutDown() throws Exception {
    ExecutorService delegate = Executors.newFixedThreadPool(2);
    ExecutorWrapper executor = new ExecutorWrapper(delegate);
    List<Integer> tasks = Lists.newCopyOnWriteArrayList();
    executor.submit(() -> tasks.add(1));
    executor.submit(() -> tasks.add(2));
    executor.shutdown();
    Truth.assertThat(tasks).containsExactly(1, 2);
    Truth.assertThat(delegate.isShutdown()).isTrue();
  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  @Test
  void testExecutorInterrupted() throws Exception {
    FutureCombiner<?> combiner = mock(FutureCombiner.class);
    ListenableFuture future = mock(ListenableFuture.class);
    staticMock(Futures.class).when(() -> Futures.whenAllSucceed(anyList()))
        .thenReturn(combiner);
    when(combiner.run(any(), any())).thenReturn(future);
    when(future.get()).thenThrow(new InterruptedException("interrupted"));
    ExecutorWrapper executor = new ExecutorWrapper();
    executor.submit(() -> {});
    executor.shutdown();
    Truth.assertThat(Thread.currentThread().isInterrupted()).isTrue();
  }

}
