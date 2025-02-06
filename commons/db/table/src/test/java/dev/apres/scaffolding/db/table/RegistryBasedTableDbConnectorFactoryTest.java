package dev.apres.scaffolding.db.table;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;

import java.util.Map;
import java.util.Set;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.DependencyRegistry;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.validation.ValidationProvider;
import dev.apres.scaffolding.model.validation.Validators;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.simple.SimpleRuleEngineProvider;
import dev.apres.scaffolding.test.Reflections;
import dev.apres.scaffolding.test.TestMockito;

class RegistryBasedTableDbConnectorFactoryTest implements TestMockito {

  @Mock
  private TableDbConnectorProvider<DbConfig1> provider1;
  @Mock
  private TableDbConnectorProvider<DbConfig2> provider2;
  @Mock
  private TableDbConnector connector1;
  @Mock
  private TableDbConnector childConnector1;
  @Mock
  private TableDbConnector connector2;
  @Mock
  private SimpleRuleEngineProvider ruleEngineProvider;
  @Mock
  private ValidationProvider validationProvider;
  @Mock
  private RuleEngine<?, ?> ruleEngine;
  @Mock
  private DependencyRegistry dependencyRegistry;

  private TableDbConnectorFactory factory;
  private DbConfig1 config1;
  private DbConfig2 config2;

  @BeforeEach
  @SuppressWarnings("deprecation")
  void beforeEach() throws Exception {

    doReturn(Validators.alwaysValid()).when(validationProvider).provide(any());
    doReturn(ruleEngine).when(ruleEngineProvider).provide(any());

    factory = new RegistryBasedTableDbConnectorFactory(
        Map.of(
            DbConfig1.class, provider1,
            DbConfig2.class, provider2
        ),
        Set.of(),
        Set.of(),
        Set.of(),
        ruleEngineProvider,
        validationProvider
    );
    Reflections.invoke(factory, "configure", new Class<?>[] { DependencyRegistry.class }, new Object[] { dependencyRegistry });

    final DbConfig1 config1Child = _DbConfig1.builder()
        .name("test1.1")
        .table("TableDb:test:1")
        .build();
    config1 = _DbConfig1.builder()
        .name("test1")
        .table("TableDb:test:1")
        .putChild("child", config1Child)
        .build();
    config2 = _DbConfig2.builder()
        .name("test2")
        .table("test2")
        .build();

    doReturn(connector1).when(provider1).provide(eq(config1), any(), any());
    doReturn(childConnector1).when(provider1).provide(eq(config1Child), any(), any());
    doReturn(connector2).when(provider2).provide(eq(config2), any(), any());
  }

  @Test
  void testConnector1() throws Exception {
    final var connector = factory.connector(config1);
    Truth.assertThat(connector).isInstanceOf(AccessControlledTableConnector.class);
    final var accessControlledConnector = (AccessControlledTableConnector) connector;
    final var validatedConnector = Reflections.getField(accessControlledConnector, "delegate");
    final var delegate = Reflections.getField(validatedConnector, "delegate");

    Truth.assertThat(delegate).isSameInstanceAs(connector1);
  }

  @Test
  void testConnector2() throws Exception {
    final var connector = factory.connector(config2);
    Truth.assertThat(connector).isInstanceOf(AccessControlledTableConnector.class);
    final var accessControlledConnector = (AccessControlledTableConnector) connector;
    final var validatedConnector = Reflections.getField(accessControlledConnector, "delegate");
    final var delegate = Reflections.getField(validatedConnector, "delegate");

    Truth.assertThat(delegate).isSameInstanceAs(connector2);
  }

  @Test
  void testChildConnector() throws Exception {
    final var connector = factory.connector(config1, "child");
    Truth.assertThat(connector).isInstanceOf(AccessControlledTableConnector.class);
    final var accessControlledConnector = (AccessControlledTableConnector) connector;
    final var validatedConnector = Reflections.getField(accessControlledConnector, "delegate");
    final var delegate = Reflections.getField(validatedConnector, "delegate");

    Truth.assertThat(delegate).isSameInstanceAs(childConnector1);
  }

  @Test
  void testMissingChildConnector() throws Exception {
    final var connector = factory.connector(config1, "missing");
    Truth.assertThat(connector).isInstanceOf(AccessControlledTableConnector.class);
    final var accessControlledConnector = (AccessControlledTableConnector) connector;
    final var validatedConnector = Reflections.getField(accessControlledConnector, "delegate");
    final var delegate = Reflections.getField(validatedConnector, "delegate");

    Truth.assertThat(delegate).isSameInstanceAs(connector1);
  }

  @Model
  interface DbConfig1 extends TableDbConfig {}

  @Model
  interface DbConfig2 extends TableDbConfig {}

}
