package dev.apres.scaffolding.concurrent;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;

public class ExecutorWrapper {

  private final ListeningExecutorService executor;
  private final List<ListenableFuture<?>> tasks = Lists.newArrayList();

  public ExecutorWrapper() {
    this(Runtime.getRuntime().availableProcessors());
  }

  public ExecutorWrapper(int threads) {
    this(Executors.newFixedThreadPool(threads));
  }

  public ExecutorWrapper(ExecutorService service) {
    super();
    this.executor = MoreExecutors.listeningDecorator(service);
  }

  public ListenableFuture<?> submit(Runnable task) {
    ListenableFuture<?> future = executor.submit(task);
    tasks.add(future);
    return future;
  }

  public <R> ListenableFuture<R> submit(Callable<R> task) {
    ListenableFuture<R> future = executor.submit(task);
    tasks.add(future);
    return future;
  }

  public void shutdown() {
    ListenableFuture<?> res = Futures.whenAllSucceed(tasks).run(() -> {}, executor);
    try {
      res.get();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (ExecutionException e) {
      throw new ConcurrentException("Error shutting down executor", e);
    }
    executor.shutdown();
  }

}
