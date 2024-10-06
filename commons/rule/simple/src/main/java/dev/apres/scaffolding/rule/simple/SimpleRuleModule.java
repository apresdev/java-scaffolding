package dev.apres.scaffolding.rule.simple;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;

@Module
public interface SimpleRuleModule {

  @Provides
  @Singleton
  static SimpleRuleEngineProvider provideSimpleRuleEngineProvider() {
    return SimpleRuleEngine::new;
  }

}
