package dev.apres.scaffolding.rest.generator.test.models;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;
import java.lang.String;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;

@Generated({ "dev.apres.scaffolding.rest.generator.source.table.TableModelGenerator" })
@Model(ignoreUnknown=true)
public interface GlobalEntityInput extends PropertyBasedObject<GlobalEntityInput> {
  @Model.Property(name="foo")
  @Nullable
  String foo();
}
