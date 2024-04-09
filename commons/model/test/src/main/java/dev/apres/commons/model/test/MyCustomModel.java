package io.lavyzon.commons.model.test;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Equals;
import io.lavyzon.commons.model.annotation.Model.HashCode;
import io.lavyzon.commons.model.annotation.Model.ToString;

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
