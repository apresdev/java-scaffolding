package dev.apres.scaffolding.model;

import java.util.Optional;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.util.Classes;

@Singleton
/* default */ class ImmutableModelNamingResolver implements ModelNamingResolver {

  private static final char PACKAGE_SEPARATOR = '.';
  private static final char INNER_CLASS_SEPARATOR = '$';
  private static final char IMPLEMENTATION_PREFIX = '_';

  @Inject
  /* default */ImmutableModelNamingResolver() {
    super();
  }

  @Override
  public boolean canBeModelType(@Nonnull Class<?> type) {
    // the Immutable annotation is not preserved at runtime, so we don't really have a way to tell
    return true;
  }

  @Override
  @Nonnull
  public Optional<Class<?>> modelImplementation(@Nonnull Class<?> baseClass) {
    String name = baseClass.getName();
    int lastDot = name.lastIndexOf(PACKAGE_SEPARATOR);
    String pkg = name.substring(0, lastDot + 1);
    String simpleName = simpleName(name.substring(lastDot + 1));

    // do not add underscore if it's already in the base name
    if (simpleName.charAt(0) == IMPLEMENTATION_PREFIX) {
      simpleName = simpleName.substring(1);
    }
    // remove part after the last underscore from the name
    // MyModel_Suffix -> _MyModel
    int lastUnderscore = simpleName.lastIndexOf(IMPLEMENTATION_PREFIX);
    if (lastUnderscore > 0) {
      simpleName = simpleName.substring(0, lastUnderscore);
    }
    return Classes.loadIfPresent(pkg + IMPLEMENTATION_PREFIX + simpleName);
  }

  @Override
  @Nonnull
  public Optional<Class<?>> modelBaseClass(@Nonnull Class<?> implementation) {
    String name = Classes.simpleName(implementation);
    if (name.charAt(0) == IMPLEMENTATION_PREFIX) {
      Optional<Class<?>> superClass = superClassOrSingleInterface(implementation);
      while (superClass.isPresent()) {
        if (Classes.simpleName(implementation).equals(IMPLEMENTATION_PREFIX + Classes.simpleName(superClass.get()))) {
          return superClass;
        }
        superClass = superClassOrSingleInterface(superClass.get());
      }
    }
    return Optional.empty();
  }

  private String simpleName(String name) {
    int innerSeparator = name.lastIndexOf(INNER_CLASS_SEPARATOR);
    if (innerSeparator > 0) {
      return name.substring(innerSeparator + 1);
    }
    return name;
  }

  private Optional<Class<?>> superClassOrSingleInterface(Class<?> type) {
    Class<?> superClass = type.getSuperclass();
    if (superClass == null || Object.class.equals(superClass)) {
      Class<?>[] interfaces = type.getInterfaces();
      if (interfaces.length == 1) {
        return Optional.of(interfaces[0]);
      }
      return Optional.empty();
    }
    return Optional.of(superClass);
  }

}
