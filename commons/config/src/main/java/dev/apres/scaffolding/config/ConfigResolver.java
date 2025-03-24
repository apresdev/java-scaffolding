package dev.apres.scaffolding.config;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.resolver.Resolver;

// resolver that can be used by applications to lookup config properties
@Singleton
/* default */ class ConfigResolver implements Resolver {

  private final Resolver resolver;

  @Inject
  /* default */ ConfigResolver(AppConfig config) {
    super();
    this.resolver = new PatternReplacementResolver(
        PatternReplacementResolver.VARIABLE_PATTERN,
        config::get
    );
  }

  @Nonnull
  @Override
  public Object resolve(@Nonnull String value, @Nonnull MissingReference missingReference) {
    throw new UnsupportedBranchException("Config resolution does not support custom missing reference behaviour, use ConfigResolver#resolve");
  }

  @Nonnull
  @Override
  public Object resolve(@Nonnull String value) {
    return resolver.resolve(value);
  }

}
