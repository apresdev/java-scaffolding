package dev.apres.scaffolding.rest.generator.test.models;

import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Entity;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.OwnershipType;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;
import java.lang.String;
import java.math.BigInteger;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.source.table.TableModelGenerator" })
@Model(ignoreUnknown=true)
@Entity(ownership=OwnershipType.Global)
public interface Widget extends PropertyBasedObject<Widget>, Createable, Updateable, Deleteable, Identifiable<BigInteger> {
  @Model.Property(name="id")
  @Nullable
  BigInteger id();

  @Model.Property(name="part")
  @Nullable
  String part();
}
