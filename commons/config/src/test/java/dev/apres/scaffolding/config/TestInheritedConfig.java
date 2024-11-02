package dev.apres.scaffolding.config;

public interface TestInheritedConfig<T> extends TestConfig<T> {

  @Override
  default String[] equalsIgnoredFields() {
    return new String[] { "publisher", "children" };
  }

  @Override
  default Flags flags() {
    return TestConfig.super.flags().allowNulls();
  }

}
