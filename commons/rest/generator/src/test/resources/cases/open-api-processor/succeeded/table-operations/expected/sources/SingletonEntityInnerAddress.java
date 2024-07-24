package dev.apres.scaffolding.rest.generator.test.models;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;
import java.lang.String;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;

/**
 * tests an inner class.
 */
@Generated({ "dev.apres.scaffolding.rest.generator.source.table.TableModelGenerator" })
@Model(ignoreUnknown=true)
public interface SingletonEntityInnerAddress extends PropertyBasedObject<SingletonEntityInnerAddress> {
  @Model.Property(name="address1")
  @Nullable
  String address1();

  @Model.Property(name="address2")
  @Nullable
  String address2();

  @Model.Property(name="city")
  @Nullable
  City city();

  @Model.Property(name="state")
  @Nullable
  State state();
}
