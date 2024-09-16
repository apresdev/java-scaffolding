package dev.apres.scaffolding.rest.auth.jwt;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.config.common.CacheConfig;
import dev.apres.scaffolding.config.common._CacheConfig;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

@Model
public interface JwtConfig extends Config {

  @Nonnull
  String issuer();

  @Nonnull
  @Property(alias = "audience", description = "The audiences the token must be issued for")
  List<String> audiences();

  @Nonnull
  @Property(description = "List of claims that must be present in the token")
  List<String> claims();

  @Nonnull
  @Property(description = "Claim values that must be set in the token")
  Map<String, Object> claimValues();

  @Nullable
  @Property(description = "HMAC key to use to validate tokens, for test purposes only")
  String hmac();

  @Nonnull
  default String jwks() {
    return Messages.format("{}/.well-known/jwks.json", issuer());
  }

  @Nonnull
  default CacheConfig cache() {
    return _CacheConfig.builder()
        .size(10L)
        .ttl(new UnitQuantity<>(6, DurationUnit.HOUR))
        .build();
  }

}
