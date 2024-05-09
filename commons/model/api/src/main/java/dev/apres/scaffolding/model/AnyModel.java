package dev.apres.scaffolding.model;

import java.util.Map;

import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;

public interface AnyModel {

  @Property(usage = PropertyUsage.ANY)
  Map<String, Object> any();

}
