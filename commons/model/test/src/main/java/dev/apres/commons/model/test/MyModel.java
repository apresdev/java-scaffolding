package dev.apres.scaffolding.model.test;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Ignore;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;

@Model
public interface MyModel extends MyBaseModel {

  @Nonnull
  List<String> men();

  @Nonnull
  List<String> women();

  @Nonnull
  Map<String, String> people();

  @Nullable
  String str();

  @Property(singular = "child")
  @Nonnull
  List<String> children();

  @Property(type = PropertyType.COMPUTED)
  @Nonnull
  default String computed() {
    return Joiner.on(",").withKeyValueSeparator("=").join(people());
  }

  @Property(type = PropertyType.LAZY)
  @Nonnull
  default List<String> lazy() {
    return ImmutableList.<String>builder()
        .addAll(men())
        .addAll(women())
        .build();
  }

  @Ignore
  @Nonnull
  default String doIt() {
    return "done";
  }

}
