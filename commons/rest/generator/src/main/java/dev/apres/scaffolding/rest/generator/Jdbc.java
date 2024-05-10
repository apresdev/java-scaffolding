package dev.apres.scaffolding.rest.generator;

public @interface Jdbc {

  /**
   * The name of the configured {@code DbConfig} that this data source should leverage.
   *
   * @return the name of the configured {@code DbConfig} that this data source should leverage.
   */
  String db();

  /**
   * The path to the query definition file.
   *
   * @return the path to the query definition file.
   */
  String queries() default "";

}
