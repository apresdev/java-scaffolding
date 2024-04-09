package dev.apres.commons.db.mysql;

import javax.annotation.Nonnull;

import dev.apres.commons.db.sql.SqlDbConfig;
import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Property;
import dev.apres.commons.model.annotation.Model.PropertyType;

@Model(typeIdentifier = "mysql")
public interface MySqlConfig extends SqlDbConfig {

  @Nonnull
  @Override
  @Property(type = PropertyType.COMPUTED)
  default String protocol() {
    return "mysql";
  }

}
