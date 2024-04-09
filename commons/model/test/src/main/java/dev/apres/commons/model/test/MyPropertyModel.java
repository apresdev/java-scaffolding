package dev.apres.scaffolding.model.test;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.property.PropertyBasedObject;

@Model
public interface MyPropertyModel extends PropertyBasedObject<MyPropertyModel> {

  @Nonnull
  @Property(alias = "string")
  String str();

  @Property(alias = "int")
  int num();

  @Nullable
  MyPropertyModel child();

  @Property(singular = "value")
  @Nonnull
  List<String> values();

  @Nonnull
  Map<String, String> map();

}
