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

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.simple.SimpleRuleEngineProvider;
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

  private TableDbConnectorFactory factory;
  private DbConfig1 config1;
  private DbConfig2 config2;

  @BeforeEach
  @SuppressWarnings("deprecation")
  void beforeEach() throws Exception {
    factory = new RegistryBasedTableDbConnectorFactory(
        Map.of(
            DbConfig1.class, provider1,
            DbConfig2.class, provider2
        ),
        Set.of(),
        ruleEngineProvider
    );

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

    doReturn(connector1).when(provider1).provide(eq(config1), any());
    doReturn(childConnector1).when(provider1).provide(eq(config1Child), any());
    doReturn(connector2).when(provider2).provide(eq(config2), any());
  }

  @Test
  void testConnector() throws Exception {
    Truth.assertThat(factory.connector(config1)).isSameInstanceAs(connector1);
    Truth.assertThat(factory.connector(config2)).isSameInstanceAs(connector2);
  }

  @Test
  void testChildConnector() throws Exception {
    Truth.assertThat(factory.connector(config1, "child")).isSameInstanceAs(childConnector1);
  }

  @Test
  void testMissingChildConnector() throws Exception {
    Truth.assertThat(factory.connector(config1, "missing")).isSameInstanceAs(connector1);
  }

  @Test
  void testTableDbConnector() throws Exception {
    Truth.assertThat(factory.connector(config2)).isSameInstanceAs(connector2);
  }

  @Model
  interface DbConfig1 extends TableDbConfig {}

  @Model
  interface DbConfig2 extends TableDbConfig {}

}
