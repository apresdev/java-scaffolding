package dev.apres.scaffolding.db.dynamodb;

import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.MutableEntity;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface TestPhoneNumber extends TestPhoneNumberInput, MutableEntity, Identifiable<String> {
}
