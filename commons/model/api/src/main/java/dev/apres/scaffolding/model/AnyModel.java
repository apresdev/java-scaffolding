package dev.apres.scaffolding.model;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;

public interface AnyModel {

  @Property(usage = PropertyUsage.ANY)
  @Nonnull
  Map<String, Object> any();

}
