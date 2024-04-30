package dev.apres.scaffolding.rest.auth.jwt;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.rest.auth.AuthConfig;

@Model(typeIdentifier = "jwt")
public interface JwtAuthConfig extends AuthConfig {

  @Nonnull
  @Property(alias = "jwt")
  List<JwtConfig> jwts();

}
