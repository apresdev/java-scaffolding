package dev.apres.scaffolding.serde.jackson;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;

import dev.apres.scaffolding.serde.polymorphism.PolymorphicBinding;

@Module
public interface JacksonSerdeTestModule {

  @Provides
  @IntoSet
  static PolymorphicBinding provideContractImpl1Binding() {
    return PolymorphicBinding.of("type1", MyJacksonContract.class, MyContractImpl1.class);
  }

  @Provides
  @IntoSet
  static PolymorphicBinding provideContractImpl2Binding() {
    return PolymorphicBinding.of("type2", MyJacksonContract.class, MyContractImpl2.class);
  }

}
