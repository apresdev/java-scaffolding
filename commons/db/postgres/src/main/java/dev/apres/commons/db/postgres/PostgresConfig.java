package io.lavyzon.commons.db.postgres;

import javax.annotation.Nonnull;

import io.lavyzon.commons.db.sql.SqlDbConfig;
import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;

@Model(typeIdentifier = "postgres")
public interface PostgresConfig extends SqlDbConfig {

  @Nonnull
  @Override
  @Property(type = PropertyType.COMPUTED)
  default String protocol() {
    return "postgresql";
  }

}
