package dev.apres.scaffolding.serde.jackson.polymorphism;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.AbstractTypeResolver;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.module.SimpleModule;

import dev.apres.scaffolding.registry.AtomicReferenceSingletonRegistry;
import dev.apres.scaffolding.registry.SingletonRegistry;
import dev.apres.scaffolding.serde.polymorphism.PolymorphicResolver;

@Singleton
/* default */ class PolymorphicTypeResolverModule extends SimpleModule {

  /* default */ static final SingletonRegistry<PolymorphicResolver> POLYMORPHIC_RESOLVER =
      new AtomicReferenceSingletonRegistry<>("polymorphic resolver");

  private final PolymorphicTypeResolver resolver;

  @Inject
  /* default */ PolymorphicTypeResolverModule(PolymorphicResolver resolver) {
    super();
    POLYMORPHIC_RESOLVER.register(resolver);
    this.resolver = new PolymorphicTypeResolver();
  }

  @Override
  public void setupModule(SetupContext context) {
    super.setupModule(context);
    // register a resolver to lookup the default type when no type identifier is provided
    context.addAbstractTypeResolver(resolver);
  }

  /* default */ static class PolymorphicTypeResolver extends AbstractTypeResolver {

    private final PolymorphicTypeIdentifierResolver typeIdentifierResolver;

    /* default */ PolymorphicTypeResolver() {
      super();
      this.typeIdentifierResolver = new PolymorphicTypeIdentifierResolver();
    }

    @Override
    public JavaType findTypeMapping(DeserializationConfig config, JavaType type) {
      return typeIdentifierResolver.getDefaultType(type, config::constructSpecializedType);
    }

  }

}
