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
import java.time.ZonedDateTime;
import java.util.UUID;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.source.table.TableModelGenerator" })
@Model(ignoreUnknown=true)
@Entity(ownership=OwnershipType.Global)
public interface GlobalEntity extends PropertyBasedObject<GlobalEntity>, Createable, Updateable, Deleteable, Identifiable<UUID> {
  @Model.Property(name="id")
  @Nullable
  UUID id();

  @Model.Property(name="foo")
  @Nullable
  String foo();

  @Model.Property(name="createdAt", usage=Model.PropertyUsage.READ_ONLY)
  @Nullable
  ZonedDateTime createdAt();

  @Model.Property(name="updatedAt", usage=Model.PropertyUsage.READ_ONLY)
  @Nullable
  ZonedDateTime updatedAt();

  @Model.Property(name="deletedAt", usage=Model.PropertyUsage.READ_ONLY)
  @Nullable
  ZonedDateTime deletedAt();
}
