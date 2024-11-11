package dev.apres.scaffolding.model.validation;

import java.util.Map;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

@Module
public interface ValidationModule {

  @Multibinds
  Map<Class<?>, Validator<?>> multiBindValidators();

  @Binds
  ValidationProvider bindValidationProvider(ValidatorRegistry registry);

}
