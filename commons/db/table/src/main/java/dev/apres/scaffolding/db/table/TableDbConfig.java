package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.DbConfig;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

@JacksonTypeInfo
public interface TableDbConfig extends DbConfig {

  @Nonnull
  @Model.Property(description = "The name of the table")
  String table();

}
