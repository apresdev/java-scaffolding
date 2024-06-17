package dev.apres.scaffolding.db.dynamodb;

import dev.apres.scaffolding.entity.MutableEntity;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface TestNumberIdentifier extends TestNumberIdentifierInput, MutableEntity {
}
