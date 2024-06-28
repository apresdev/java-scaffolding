package dev.apres.scaffolding.rest.generator;

public @interface DataOperations {

  String operations();

  String openApiSpec();

  String reportEndpoint() default "";

}
