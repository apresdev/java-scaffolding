package dev.apres.scaffolding.rest.generator;

public @interface Source {

  Table table() default @Table(db = "");

  Jdbc jdbc() default @Jdbc(db = "");

}
