package io.lavyzon.commons.model.test;

import java.util.List;
import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.test.MySecrets.MySecret;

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
