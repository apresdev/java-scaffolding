package dev.apres.scaffolding.db.dynamodb;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;

@Model
public interface TestPhoneNumberInput extends PropertyBasedObject<TestPhoneNumberInput> {

  @Nonnull
  String phone();

}
