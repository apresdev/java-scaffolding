package dev.apres.scaffolding.db.mysql;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.sql.SqlDbConfig;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;

@Model(typeIdentifier = "mysql")
public interface MySqlConfig extends SqlDbConfig {

  @Nonnull
  @Override
  @Property(type = PropertyType.COMPUTED)
  default String protocol() {
    return "mysql";
  }

}
