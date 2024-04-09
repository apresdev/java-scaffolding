package dev.apres.commons.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.commons.config.AppConfig;
import dev.apres.commons.config.common.InheritedConfig;
import dev.apres.commons.model.annotation.Model;

@Model
public interface TestInheritedAppConfig extends AppConfig {

  @Nonnull
  TestInheritedConfig inherited();

  @Model
  interface TestInheritedConfig extends InheritedConfig<TestInheritedConfig> {

    @Nonnull
    String str();

    int num();

    @Nonnull
    List<String> list();

    @Nonnull
    Map<String, Object> map();

  }

}
