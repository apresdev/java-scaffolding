package dev.apres.scaffolding.app.bootstrap;

import java.io.File;
import java.util.List;

import com.google.common.base.Splitter;
import com.google.common.base.StandardSystemProperty;
import com.google.common.base.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.message.Messages;

@SuppressWarnings("PMD.GuardLogStatement")
/* default */ final class EnvironmentLogger {

  private static final Logger LOG = LoggerFactory.getLogger(EnvironmentLogger.class);

  private static final Iterable<StandardSystemProperty> TO_LOG = List.of(
      StandardSystemProperty.USER_NAME,
      StandardSystemProperty.USER_HOME,
      StandardSystemProperty.USER_DIR,
      StandardSystemProperty.JAVA_HOME,
      StandardSystemProperty.JAVA_VERSION,
      StandardSystemProperty.JAVA_IO_TMPDIR,
      StandardSystemProperty.JAVA_LIBRARY_PATH
  );
  private static final StandardSystemProperty CLASS_PATH = StandardSystemProperty.JAVA_CLASS_PATH;
  private static final int PAD_MIN_LENGTH = 18;
  private static final int JAR_PAD_MIN_LENGTH = 50;
  private static final char PAD_CHAR = ' ';

  private EnvironmentLogger() {
    throw new AssertionError();
  }

  /* default */ static void log(String identifier) {
    LOG.info("Bootstrapped {}", identifier);
    TO_LOG.forEach(EnvironmentLogger::log);
    LOG.trace("{}: {}", pad(CLASS_PATH.key()), classpath());
  }

  private static void log(StandardSystemProperty property) {
    log(property.key(), property.value());
  }

  private static void log(String key, String value) {
    LOG.debug("{}: {}", pad(key), value);
  }

  private static String pad(String key) {
    return Strings.padEnd(key, PAD_MIN_LENGTH, PAD_CHAR);
  }

  private static String classpath() {
    // make the classpath easily readable by showing one entry per line, and showing JAR file names first without the path
    StringBuilder classpath = new StringBuilder();
    Splitter.on(File.pathSeparatorChar)
        .splitToStream(CLASS_PATH.value())
        .map(path -> path.endsWith(".jar") ? jar(path) : path)
        .sorted()
        .forEach(path -> classpath.append("\n  ").append(path));
    return classpath.toString();
  }

  private static String jar(String path) {
    String file = path.substring(path.lastIndexOf(File.separatorChar) + 1);
    // file.jar    -> /path/to/file.jar
    return Messages.format("{} -> {}", Strings.padEnd(file, JAR_PAD_MIN_LENGTH, PAD_CHAR), path);
  }

}
