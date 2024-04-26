package dev.apres.scaffolding;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class Defaults {

  public static final Locale DEFAULT_LOCALE = Locale.ENGLISH;
  public static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
  public static final String DEFAULT_REDACTED = "***";

  private Defaults() {
    throw new AssertionError();
  }

}
