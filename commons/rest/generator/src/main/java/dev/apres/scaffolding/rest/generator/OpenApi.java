package dev.apres.scaffolding.rest.generator;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.CLASS)
public @interface OpenApi {

  enum Implementation {
    JDBC
  }

  String spec();

  String queries();

  Implementation implementation() default Implementation.JDBC;

  Operation[] operations() default {};

  String reportEndpoint() default  "";

  Operation[] reports() default {};

  @Retention(RetentionPolicy.CLASS)
  @interface Operation {

    String value();

    String response() default "200";

    String contentType() default "application/json";

  }

}
