package dev.apres.commons.db.sql.jdbc;

import javax.inject.Singleton;

import dagger.Component;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.ObservationRegistry.ObservationConfig;
import org.mockito.Mock;

import dev.apres.commons.date.DatesModule;
import dev.apres.commons.db.sql.TestSqlDbConnector;
import dev.apres.commons.lifecycle.Terminator;
import dev.apres.commons.lifecycle.Terminator.Priority;
import dev.apres.commons.serde.Converter;
import dev.apres.commons.serde.jackson.DefaultJacksonModule;
import dev.apres.commons.serde.jackson.converter.JacksonConverterModule;
import dev.apres.commons.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.commons.test.BaseTest;
import dev.apres.commons.tracing.TracingManager;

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
    JdbcConnector<C> connector = (JdbcConnector<C>) provider.get(config);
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
