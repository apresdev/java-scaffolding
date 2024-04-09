package io.lavyzon.commons.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyUsage;

@Model
/* default */ interface PartialConfig {

  @Nonnull
  @Property(singular = "include")
  List<String> includes();

  @Nonnull
  @Property(usage = PropertyUsage.ANY)
  Map<String, Object> config();

}
