package io.lavyzon.commons.model.test;

import java.util.Map;
import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.property.PropertyBasedObject;

@Model
public interface MyModelWithAny extends PropertyBasedObject<MyModelWithAny> {

  @Nonnull
  String str();

  @Nonnull
  @Property(usage = Model.PropertyUsage.ANY)
  Map<String, Object> any();

}
