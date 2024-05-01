package dev.apres.scaffolding.rest.auth;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.rest.PathBasedConfig;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

@Model
@JacksonTypeInfo
public interface AuthConfig extends Config {

  @Nonnull
  @Property(alias = "authn")
  List<PathBasedConfig> authentication();

  @Nonnull
  @Property(alias = "authz")
  List<PathBasedConfig> authorization();

}
