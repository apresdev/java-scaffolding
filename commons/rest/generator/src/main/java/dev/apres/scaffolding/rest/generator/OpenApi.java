package dev.apres.scaffolding.rest.generator;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.CLASS)
public @interface OpenApi {

  enum Implementation {
    JDBC,
    TABLE
  }

  String spec();

  String queries();

  Implementation implementation() default Implementation.JDBC;

  Operation[] operations() default {};

  String reportEndpoint() default "";

  Operation[] reports() default {};

  Source[] sources() default {};

  @Retention(RetentionPolicy.CLASS)
  @interface Operation {

    Action action() default Action.QUERY;

    String value();

    String response() default "200";

    String contentType() default "application/json";

    String entity() default "";

  }

  @interface Source {

    Implementation implementation() default Implementation.JDBC;

    String db() default "";

    Operation[] operations();

  }

}
