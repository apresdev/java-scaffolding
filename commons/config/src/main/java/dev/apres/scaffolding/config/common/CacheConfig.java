package dev.apres.scaffolding.config.common;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

@Model
public interface CacheConfig extends Config {

  long size();

  @Nonnull
  UnitQuantity<DurationUnit> ttl();

}
