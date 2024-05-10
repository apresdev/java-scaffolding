package dev.apres.scaffolding.rest.generator;

public @interface DataOperations {

  String operations();

  String openApiSpec();

  String reportEndpoint() default "";

  /**
   * The collection of supported data sources.
   *
   * @return the collection of supported data sources.
   */
  Source[] sources();

}
