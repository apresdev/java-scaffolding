package dev.apres.scaffolding.version;

import com.google.common.truth.Truth;
import org.apiguardian.api.API;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class VersionTest extends BaseTest implements TestModelObject<Version>, TestDates {

  private static final Version DEFAULT_VERSION = new Version("local", "no-jar", "now", "HEAD");

  @Override
  public InstanceWrapper<Version> instances() {
    return new InstanceWrapper<>(
        () -> new Version("1.2.3", "45", MOCK_DATE, "abcd1234"),
        new Version("1.2.3.4", "1", MOCK_DATE, "bcd1235")
    );
  }

  @Test
  void testLoadForClassNotInJar() throws Exception {
    Truth.assertThat(Version.loadFor(getClass())).isEqualTo(DEFAULT_VERSION);
  }

  @Test
  void testLoadForClassInJar() throws Exception {
    // we can't really test with a JAR that has the right manifest entries
    // just check that we can load the implementation version from a stable API, in a JAR, with a manifest
    Truth.assertThat(Version.loadFor(API.class, "Implementation-Version", "Bnd-LastModified", "Build-Date", "Build-Revision"))
        .isEqualTo(new Version("1.1.2", "1624798392241", "2021-06-27", "aa952a1b9d5b4e9cc0af853e2c140c2455b397be"));
  }

  @Test
  void testBadUrl() throws Exception {
    staticMock(Messages.class).when(() -> Messages.format(anyString(), any(Object.class))).thenReturn("bad url");
    Truth.assertThat(Version.loadFor(API.class)).isEqualTo(DEFAULT_VERSION);
  }

}
