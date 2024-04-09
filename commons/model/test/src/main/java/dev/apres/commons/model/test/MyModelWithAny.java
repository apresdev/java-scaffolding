package dev.apres.scaffolding.model.test;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.property.PropertyBasedObject;

@Model
public interface MyModelWithAny extends PropertyBasedObject<MyModelWithAny> {

  @Nonnull
  String str();

  @Nonnull
  @Property(usage = Model.PropertyUsage.ANY)
  Map<String, Object> any();

}
