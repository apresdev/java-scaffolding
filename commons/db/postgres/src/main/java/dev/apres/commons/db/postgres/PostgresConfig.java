package dev.apres.commons.db.postgres;

import javax.annotation.Nonnull;

import dev.apres.commons.db.sql.SqlDbConfig;
import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Property;
import dev.apres.commons.model.annotation.Model.PropertyType;

@Model(typeIdentifier = "postgres")
public interface PostgresConfig extends SqlDbConfig {

  @Nonnull
  @Override
  @Property(type = PropertyType.COMPUTED)
  default String protocol() {
    return "postgresql";
  }

}
