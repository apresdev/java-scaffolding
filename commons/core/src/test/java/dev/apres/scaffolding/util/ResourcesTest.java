package dev.apres.scaffolding.util;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.common.truth.Truth;
import io.github.classgraph.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class ResourcesTest extends BaseTest implements TestUtilities {

  @AfterEach
  void afterEach() throws Exception {
    AtomicBoolean closed = getField(Resources.class, AtomicBoolean.class);
    if (closed.get()) {
      setField(getField(Resources.class, LazyReference.class), boolean.class, true);
      closed.set(false);
    }
  }

  @Test
  void testFind() throws Exception {
    Optional<Resource> resource = Resources.find("test.resource");
    Truth.assertThat(resource).isPresent();
  }

  @Test
  void testFindMissing() throws Exception {
    Optional<Resource> resource = Resources.find("test.missing");
    Truth.assertThat(resource).isEmpty();
  }

  @Test
  void testFindMultiple() throws Exception {
    Truth.assertThat(Resources.scanClassPath().getResourcesWithPath("META-INF/MANIFEST.MF")).isNotEmpty();
    Optional<Resource> resource = Resources.find("META-INF/MANIFEST.MF");
    Truth.assertThat(resource).isEmpty();
  }

  @Test
  void testClose() throws Exception {
    testFind();
    Resources.closeClassPathScanResult();
    Assertions.assertThrows(UnsupportedBranchException.class, Resources::scanClassPath);
  }

  @Test
  void testCloseAlreadyClosed() throws Exception {
    Resources.closeClassPathScanResult();
    Assertions.assertThrows(UnsupportedBranchException.class, Resources::scanClassPath);
    Resources.closeClassPathScanResult();
    Assertions.assertThrows(UnsupportedBranchException.class, Resources::scanClassPath);
  }

  @Test
  void testCloseNotScanned() throws Exception {
    afterEach();
    Resources.closeClassPathScanResult();
    Assertions.assertThrows(UnsupportedBranchException.class, Resources::scanClassPath);
  }

}
