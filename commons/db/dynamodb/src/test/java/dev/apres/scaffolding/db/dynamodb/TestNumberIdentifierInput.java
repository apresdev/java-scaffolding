package dev.apres.scaffolding.db.dynamodb;

import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface TestNumberIdentifierInput extends Identifiable<Number> {
}
