package dev.apres.scaffolding.db.dynamodb;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;

@Model
public interface TestPhoneNumberInput extends PropertyBasedObject<TestPhoneNumberInput> {

  String phone();

}
