package dev.apres.scaffolding.model.test;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Equals;
import dev.apres.scaffolding.model.annotation.Model.HashCode;
import dev.apres.scaffolding.model.annotation.Model.ToString;

@Model
public interface MyCustomModel extends MyString {

  int num();

  @ToString
  default String myString() {
    return str();
  }

  @Equals
  default boolean myEquals(Object other) {
    return other instanceof MyCustomModel model && str().equals(model.str());
  }

  @HashCode
  default int myHashCode() {
    return str().hashCode();
  }

}
