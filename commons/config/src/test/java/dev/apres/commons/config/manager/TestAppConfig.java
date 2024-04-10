package dev.apres.scaffolding.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;

@Model
public interface TestAppConfig extends AppConfig {

  @Nonnull
  List<String> list();

  @Nonnull
  List<String> other();

  @Nonnull
  Map<String, Object> map();

  @Nullable
  NestedConfig nested();

  @Nullable
  String nullable();

  @Nonnull
  @Property(name = "java-default")
  default String javaDefault() {
    return "java";
  }

  @Nonnull
  @Property(name = "reference-default")
  default String referenceDefault() {
    return "${process}";
  }

  @Nonnull
  @Property(type = PropertyType.COMPUTED)
  default String computed() {
    return "computed";
  }

  @Model
  interface NestedConfig extends Config {

    @Nonnull
    default String str() {
      return "str";
    }

    default int num() {
      return 2;
    }

  }

}
