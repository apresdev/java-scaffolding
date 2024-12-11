package dev.apres.scaffolding.db.dynamodb;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;

@Model
public interface TestComplexInput extends PropertyBasedObject<TestComplexInput> {

  @Nonnull
  String name();

  @Nullable
  List<String> owners();

  @Nonnull
  Coordinates coordinates();

}
