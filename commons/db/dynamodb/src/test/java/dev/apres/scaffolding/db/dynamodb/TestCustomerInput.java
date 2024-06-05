package dev.apres.scaffolding.db.dynamodb;

import java.time.ZonedDateTime;

import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface TestCustomerInput extends Identifiable<String> {

  String name();

  String email();

  ZonedDateTime regDate();

}

