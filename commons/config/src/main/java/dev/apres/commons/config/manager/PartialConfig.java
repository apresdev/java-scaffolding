package dev.apres.scaffolding.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;

@Model
/* default */ interface PartialConfig {

  @Nonnull
  @Property(singular = "include")
  List<String> includes();

  @Nonnull
  @Property(usage = PropertyUsage.ANY)
  Map<String, Object> config();

}
