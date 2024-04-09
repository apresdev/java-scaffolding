package io.lavyzon.commons.db.mysql;

import javax.annotation.Nonnull;

import io.lavyzon.commons.db.sql.SqlDbConfig;
import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;

@Model(typeIdentifier = "mysql")
public interface MySqlConfig extends SqlDbConfig {

  @Nonnull
  @Override
  @Property(type = PropertyType.COMPUTED)
  default String protocol() {
    return "mysql";
  }

}
