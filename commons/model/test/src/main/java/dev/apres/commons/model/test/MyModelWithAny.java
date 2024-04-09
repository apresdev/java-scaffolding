package dev.apres.commons.model.test;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Property;
import dev.apres.commons.property.PropertyBasedObject;

@Model
public interface MyModelWithAny extends PropertyBasedObject<MyModelWithAny> {

  @Nonnull
  String str();

  @Nonnull
  @Property(usage = Model.PropertyUsage.ANY)
  Map<String, Object> any();

}
