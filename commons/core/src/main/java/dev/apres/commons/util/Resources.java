package dev.apres.scaffolding.util;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.Resource;
import io.github.classgraph.ResourceList;
import io.github.classgraph.ScanResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Utility to help find resources in the classpath.
 *
 * <p>These are simple helpers around {@link io.github.classgraph.ClassGraph}.
 */
public final class Resources {

  private static final Logger LOG = LoggerFactory.getLogger(Resources.class);

  private static final LazyReference<ScanResult> SCAN_RESULT = LazyReference.reference(() -> new ClassGraph().scan());
  private static final AtomicBoolean CLOSED = new AtomicBoolean(false);

  private Resources() {
    throw new AssertionError();
  }

  /**
   * Provides a cached {@link ScanResult}, or computed it if not already initialized.
   */
  public static ScanResult scanClassPath() {
    Check.that(!CLOSED.get())
        .otherwise(() -> SimpleMessage.of(
            """
            Trying to re-use a classpath scan result that has already been closed. \
            Provide your own ScanResult when using this beyond the initial startup of an application"""
        ), UnsupportedBranchException::new);
    return SCAN_RESULT.get();
  }

  /**
   * Returns the sole resource matching the provided name, or {@link Optional#empty()} if there is no resource with that name or multiple resources.
   */
  public static Optional<Resource> find(String name) {
    return find(scanClassPath(), name);
  }

  /**
   * Given a {@link ScanResult}, returns the sole resource matching the provided name, or {@link Optional#empty()} if there is no resource with that
   * name or multiple resources.
   *
   * <p>The user is responsible for closing the {@link ScanResult}.
   */
  @SuppressWarnings("PMD.CloseResource")
  public static Optional<Resource> find(ScanResult result, String name) {
    ResourceList resources = result.getResourcesWithPath(name);
    int size = resources.size();
    if (size == 1) {
      return Optional.of(resources.get(0));
    }
    if (size > 1) {
      LOG.warn("Multiple resources found matching {} when only one was expected", name);
    }
    return Optional.empty();
  }

  /**
   * Closes the cached scan result.
   */
  public static void closeClassPathScanResult() {
    CLOSED.set(true);
    if (SCAN_RESULT.computed()) {
      SCAN_RESULT.get().close();
    }
  }

}
