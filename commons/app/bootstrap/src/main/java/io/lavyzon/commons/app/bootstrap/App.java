package io.lavyzon.commons.app.bootstrap;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import io.lavyzon.commons.config.AppConfig;
import io.lavyzon.commons.config.EmptyAppConfig;

/**
 * Annotation to denote the interface with the Dagger dependencies required by the application.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.CLASS)
public @interface App {

  /**
   * The {@link AppConfig} expected by the application.
   */
  Class<? extends AppConfig> config() default EmptyAppConfig.class;

  /**
   * The Dagger modules required by the application.
   */
  Class<?>[] modules() default {};

  /**
   * Annotation to denote the {@link AppConfig} used by the application.
   */
  @Target(ElementType.TYPE)
  @Retention(RetentionPolicy.CLASS)
  @interface Config {}

  /**
   * Annotation to denote the Dagger component builder to use to bind instances at component creation.
   */
  @Target(ElementType.TYPE)
  @Retention(RetentionPolicy.CLASS)
  @interface Builder {}

}
