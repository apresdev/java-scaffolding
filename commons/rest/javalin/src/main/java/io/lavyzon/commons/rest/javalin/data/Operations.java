package io.lavyzon.commons.rest.javalin.data;

import java.util.Map;
import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;

@Model
public interface Operations {

  @Nonnull
  @Property(description = "The name of the property with the DB configuration to use")
  String db();

  @Nonnull
  Map<String, QueryOperation> operations();

}
