package dev.apres.scaffolding.model.test;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.test.MySecrets.MySecret;

@Model
public interface MyParameterizedModel<T extends MyString> {

  @Nonnull
  @Property(singular = "child")
  List<T> children();

  @Model
  interface MyListOfParameterizedModels<T extends MySecret> {

    @Nonnull
    @Property(singular = "child")
    List<T> children();

  }

}
