package dev.apres.scaffolding.concurrent;

import java.util.List;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;

public class TestExecutorService extends AbstractExecutorService {

  private final ListeningExecutorService delegate;
  private final List<ListenableFuture<?>> futures = Lists.newArrayList();

  public TestExecutorService() {
    super();
    this.delegate = MoreExecutors.listeningDecorator(Executors.newFixedThreadPool(Math.max(3, Runtime.getRuntime().availableProcessors())));
  }

  @Override
  public void shutdown() {
    delegate.shutdown();
  }

  @Nonnull
  @Override
  public List<Runnable> shutdownNow() {
    return delegate.shutdownNow();
  }

  @Override
  public boolean isShutdown() {
    return delegate.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return delegate.isTerminated();
  }

  @Override
  public boolean awaitTermination(long timeout, @Nonnull TimeUnit unit) throws InterruptedException {
    return delegate.awaitTermination(timeout, unit);
  }

  @Override
  public void execute(@Nonnull Runnable command) {
    delegate.execute(command);
  }

  @Nonnull
  @Override
  public Future<?> submit(@Nonnull Runnable task) {
    return wrap(delegate.submit(task));
  }

  @Nonnull
  @Override
  public <T> Future<T> submit(@Nonnull Runnable task, T result) {
    return wrap(delegate.submit(task, result));
  }

  @Nonnull
  @Override
  public <T> Future<T> submit(@Nonnull Callable<T> task) {
    return wrap(delegate.submit(task));
  }

  public List<CompletedFuture> waitForTasks() throws Exception {
    return waitForTasks(false);
  }

  public List<CompletedFuture> waitForTasks(boolean reThrow) throws Exception {
    ImmutableList.Builder<CompletedFuture> completed = ImmutableList.builder();
    for (ListenableFuture<?> future : futures) {
      try {
        completed.add(new CompletedFuture(future.get()));
      } catch (ExecutionException e) {
        if (reThrow) {
          throw e;
        }
        completed.add(new CompletedFuture(e));
      }
    }
    return completed.build();
  }

  public List<CompletedFuture> shutdownAndWaitForTasks() throws Exception {
    return shutdownAndWaitForTasks(true);
  }

  public List<CompletedFuture> shutdownAndWaitForTasks(boolean reThrow) throws Exception {
    delegate.shutdown();
    return waitForTasks(reThrow);
  }

  private <T> Future<T> wrap(ListenableFuture<T> future) {
    futures.add(future);
    return future;
  }

  public record CompletedFuture(Object result, ExecutionException error) {

    CompletedFuture(Object value) {
      this(value, null);
    }

    CompletedFuture(ExecutionException error) {
      this(null, error);
    }

    public boolean isSuccessful() {
      return error == null;
    }

  }

}
