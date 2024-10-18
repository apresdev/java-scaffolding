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
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.source.table.TableModelGenerator" })
@Model(ignoreUnknown=true)
@Entity(ownership=OwnershipType.User)
public interface SingletonEntity extends PropertyBasedObject<SingletonEntity>, Createable, Updateable, Deleteable, Identifiable<UUID> {
  @Model.Property(name="id")
  @Nonnull
  UUID id();

  /**
   * tests the list generator.
   */
  @Model.Property(name="values", description="tests the list generator")
  @Nonnull
  List<String> values();

  /**
   * tests the @Secret annotation.
   */
  @Model.Property(name="secret", description="tests the @Secret annotation")
  @Model.Secret
  @Nullable
  String secret();

  /**
   * tests a calculated field.
   */
  @Model.Property(name="count", usage=Model.PropertyUsage.READ_ONLY, description="tests a calculated field")
  @Nullable
  BigInteger count();

  /**
   * tests an inner class.
   */
  @Model.Property(name="address", description="tests an inner class")
  @Nullable
  SingletonEntityInnerAddress address();

  /**
   * tests an read only property.
   */
  @Model.Property(name="createdAt", usage=Model.PropertyUsage.READ_ONLY, description="tests an read only property")
  @Nullable
  ZonedDateTime createdAt();

  @Model.Property(name="updatedAt", usage=Model.PropertyUsage.READ_ONLY)
  @Nullable
  ZonedDateTime updatedAt();

  @Model.Property(name="deletedAt", usage=Model.PropertyUsage.READ_ONLY)
  @Nullable
  ZonedDateTime deletedAt();
}
