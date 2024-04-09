package dev.apres.scaffolding.serde.polymorphism;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.Maps;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.ModelNamingResolver;
import dev.apres.scaffolding.util.Check;

@Singleton
/* default */ class PolymorphicBindingRegistry implements PolymorphicResolver {

  // maps an implementation to its type identifier
  private final Map<Class<?>, String> typeIdentifiers = new ConcurrentHashMap<>();
  // maps a contract to its known implementations (class+type identifier)
  private final Map<Class<?>, Map<String, Class<?>>> contracts = new ConcurrentHashMap<>();

  @Inject
  /* default */ PolymorphicBindingRegistry(Set<PolymorphicBinding> bindings, Set<ModelNamingResolver> modelNamingResolvers) {
    super();
    for (PolymorphicBinding binding : bindings) {
      register(binding, modelNamingResolvers);
    }
  }

  @Nonnull
  @Override
  public Optional<String> typeIdentifier(@Nonnull Class<?> implementation) {
    return Optional.ofNullable(typeIdentifiers.get(implementation));
  }

  @Nonnull
  @Override
  public Optional<Class<?>> implementation(@Nonnull Class<?> contract, @Nonnull String name) {
    return Optional.ofNullable(implementations(contract).get(name));
  }

  private Map<String, Class<?>> implementations(Class<?> contract) {
    return contracts.computeIfAbsent(contract, k -> Maps.newConcurrentMap());
  }

  private void register(PolymorphicBinding binding, Set<? extends ModelNamingResolver> modelNamingResolvers) {
    String typeIdentifier = binding.typeIdentifier();
    Class<?> implementation = binding.implementation();
    register(typeIdentifier, implementation);
    // check if the implementation is maybe the base class for a generated model objects, if so register the actual implementation
    for (ModelNamingResolver resolver : modelNamingResolvers) {
      resolver.modelImplementation(implementation)
          .ifPresent(modelImplementation -> register(typeIdentifier, modelImplementation));
    }

    // add the implementation for the contract, making sure the name wasn't already reserved by another implementation
    Class<?> existing = implementations(binding.contract()).put(typeIdentifier, implementation);
    Check.that(existing == null)
        .otherwise(() -> SimpleMessage.of(
            "Implementation for type identifier '{}' already registered as {}, can't change to {}",
            typeIdentifier,
            existing,
            implementation
        ));
  }

  private void register(String typeIdentifier, Class<?> implementation) {
    // make sure that the same implementation is not registered multiple times with different names
    String existing = typeIdentifiers.put(implementation, typeIdentifier);
    Check.that(existing == null || existing.equals(typeIdentifier))
        .otherwise(() -> SimpleMessage.of(
            "Type identifier for {} is already registered as '{}', can't change to '{}'",
            implementation,
            existing,
            typeIdentifier
        ));
  }

}
