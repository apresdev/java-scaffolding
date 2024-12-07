package dev.apres.scaffolding.db.dynamodb;

import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.MutableEntity;
import dev.apres.scaffolding.model.annotation.Model;

@Model(ignoreUnknown = true)
public interface TestComplex extends TestComplexInput, Identifiable<String>, MutableEntity {

}
