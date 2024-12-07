package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.util.Check;

@Model
public interface EntityName {

  @Nonnull
  String name();

  @Model.ToString
  default String doToString() {
    return this.name();
  }

  static <T> EntityName fromClass(@Nonnull final Class<T> clazz) {
    Check.notNull(clazz, "clazz");
    return _EntityName.builder()
        .name(clazz.getSimpleName())
        .build();
  }

  static EntityName of(@Nonnull final String name) {
    Check.notEmpty(name, "name");
    return _EntityName.builder()
        .name(name)
        .build();
  }

}
