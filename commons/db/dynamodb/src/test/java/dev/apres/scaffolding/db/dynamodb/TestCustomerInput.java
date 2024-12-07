package dev.apres.scaffolding.db.dynamodb;

import java.time.ZonedDateTime;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;

@Model
public interface TestCustomerInput extends Identifiable<String>, PropertyBasedObject<TestCustomerInput> {

  @Nonnull
  String name();

  @Nullable
  String email();

  @Nonnull
  ZonedDateTime regDate();

  @Nullable
  List<String> items();

}
