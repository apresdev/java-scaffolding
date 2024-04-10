package dev.apres.scaffolding.serde.jackson.config;

import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.AbstractTypeResolver;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.module.SimpleModule;

import dev.apres.scaffolding.model.ModelNamingResolver;

@Singleton
/* default */ class ModelObjectModule extends SimpleModule {

  private final ModelTypeResolver resolver;

  @Inject
  /* default */ ModelObjectModule(Set<ModelNamingResolver> resolvers) {
    super();
    this.resolver = new ModelTypeResolver(resolvers);
  }

  @Override
  public void setupModule(SetupContext context) {
    super.setupModule(context);
    context.addAbstractTypeResolver(resolver);
  }

  private static class ModelTypeResolver extends AbstractTypeResolver {

    private final Set<ModelNamingResolver> resolvers;

    /* default */ ModelTypeResolver(Set<ModelNamingResolver> resolvers) {
      super();
      this.resolvers = resolvers;
    }

    @Override
    public JavaType findTypeMapping(DeserializationConfig config, JavaType type) {
      Class<?> baseClass = type.getRawClass();
      if (isNotConcrete(baseClass) && !isSimpleType(baseClass)) {
        for (ModelNamingResolver resolver : resolvers) {
          Optional<Class<?>> implementation = resolver.modelImplementation(baseClass);
          if (implementation.isPresent()) {
            return config.constructSpecializedType(type, implementation.get());
          }
        }
      }
      return super.findTypeMapping(config, type);
    }

    private boolean isNotConcrete(Class<?> type) {
      // it's not an interface or abstract class
      return type.isInterface() || Modifier.isAbstract(type.getModifiers());
    }

    private boolean isSimpleType(Class<?> type) {
      return type.isPrimitive()
             || Map.class.isAssignableFrom(type)
             || Iterable.class.isAssignableFrom(type)
             || Number.class.isAssignableFrom(type);
    }

  }

}
