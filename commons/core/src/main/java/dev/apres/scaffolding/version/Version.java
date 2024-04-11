package dev.apres.scaffolding.version;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.jar.Attributes;
import java.util.jar.Attributes.Name;
import java.util.jar.Manifest;

import com.google.common.annotations.VisibleForTesting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.message.Messages;

/**
 * Wraps the version information in the manifest of a JAR file.
 *
 * @param semver the semver
 * @param build the build number that produced this version
 * @param time the time of the build that produced this version
 * @param revision the revision history the build was running from
 */
public record Version(String semver, String build, String time, String revision) {

  private static final Logger LOG = LoggerFactory.getLogger(Version.class);

  private static final String JAR_EXTENSION = ".jar";
  private static final String MANIFEST_LOCATION = "jar:{}!/META-INF/MANIFEST.MF";
  private static final String IMPLEMENTATION_VERSION = Name.IMPLEMENTATION_VERSION.toString();
  private static final String DEFAULT_SEMVER = "local";
  private static final String DEFAULT_BUILD = "no-jar";
  private static final String DEFAULT_TIME = "now";
  private static final String DEFAULT_REVISION = "HEAD";

  public static final String VERSION = "X-Build-Version";
  public static final String SEMVER = "X-Build-Semver";
  public static final String BUILD = "X-Build-Number";
  public static final String TIME = "X-Build-Time";
  public static final String REVISION = "X-Build-Revision";

  @Override
  public String toString() {
    return Messages.format("{}#{}@{}, revision: {}", semver, build, time, revision);
  }

  /**
   * Loads the manifest of the JAR the provided class is declared in and creates a new version record from its attributes.
   *
   * <p>It uses:
   * <ul>
   *   <li>{@link Name#IMPLEMENTATION_VERSION} for {@link #semver}</li>
   *   <li>{@code X-Build-Number} for {@link #build}</li>
   *   <li>{@code X-Build-Time} for {@link #time}</li>
   *   <li>{@code X-Build-Revision} for {@link #revision}</li>
   * </ul>
   */
  public static Version loadFor(Class<?> type) {
    return loadFor(type, IMPLEMENTATION_VERSION, BUILD, TIME, REVISION);
  }

  @VisibleForTesting
  /* default */ static Version loadFor(Class<?> type, String semverAttribute, String buildAttribute, String timeAttribute, String revisionAttribute) {
    Attributes attributes = loadManifest(type);
    String semver = getValue(attributes, semverAttribute, DEFAULT_SEMVER);
    String build = getValue(attributes, buildAttribute, DEFAULT_BUILD);
    String time = getValue(attributes, timeAttribute, DEFAULT_TIME);
    String revision = getValue(attributes, revisionAttribute, DEFAULT_REVISION);
    return new Version(semver, build, time, revision);
  }

  private static String getValue(Attributes attributes, String name, String defaultValue) {
    String value = attributes.getValue(name);
    return value == null ? defaultValue : value;
  }

  private static Attributes loadManifest(Class<?> type) {
    URL location = type.getProtectionDomain().getCodeSource().getLocation();
    String url = location.toExternalForm();
    if (url.contains(JAR_EXTENSION)) {
      try (InputStream stream = new URL(Messages.format(MANIFEST_LOCATION, url)).openStream()) {
        return new Manifest(stream).getMainAttributes();
      } catch (IOException e) {
        LOG.error("Error loading manifest for JAR {} containing {}", url, type);
      }
    }
    return new Attributes();
  }

}
