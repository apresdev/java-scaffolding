package dev.apres.scaffolding.db.sql.jdbc;

import javax.inject.Singleton;

import dagger.Component;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.ObservationRegistry.ObservationConfig;
import org.mockito.Mock;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.db.sql.TestSqlDbConnector;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.converter.JacksonConverterModule;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.tracing.TracingManager;

public abstract class BaseJdbcConnectorTest<C extends JdbcConfig> extends BaseTest implements TestSqlDbConnector, TestWithJacksonPolymorphism {

  @Mock
  protected Terminator terminator;
  @Mock
  protected TracingManager tracingManager;
  @Mock
  protected ObservationRegistry registry;
  @Mock
  protected ObservationConfig observationConfig;

  protected void configure(BaseJdbcConnectorProvider<C> provider) {
    provider.configure(terminator, tracingManager, DaggerBaseJdbcConnectorTest_JacksonComponent.create().converter());
  }

  @SuppressWarnings({ "unchecked", "deprecation" })
  protected JdbcConnector<C> connector(BaseJdbcConnectorProvider<C> provider, C config) {
    configure(provider);
    when(tracingManager.registry()).thenReturn(registry);
    when(registry.observationConfig()).thenReturn(observationConfig);
    JdbcConnector<C> connector = (JdbcConnector<C>) LogAwareSingleton.build(() -> provider.get(config));
    connector.init();
    verify(terminator, times(1)).register(connector, Priority.LOW);
    return connector;
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          JacksonConverterModule.class,
          DatesModule.class
      }
  )
  interface JacksonComponent {

    Converter converter();

  }

}
