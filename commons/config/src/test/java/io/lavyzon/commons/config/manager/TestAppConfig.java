package io.lavyzon.commons.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.config.AppConfig;
import io.lavyzon.commons.config.Config;
import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;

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
