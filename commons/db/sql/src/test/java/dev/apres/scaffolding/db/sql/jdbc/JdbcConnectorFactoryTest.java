package dev.apres.scaffolding.db.sql.jdbc;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.db.sql.SqlDbConfig;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.lifecycle.DependencyRegistry;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.BaseTest;

class JdbcConnectorFactoryTest extends BaseTest {

  @Mock
  private JdbcConnectorProvider<?> provider1;
  @Mock
  private JdbcConnectorProvider<?> provider2;
  @Mock
  private SqlDbConnector connector1;
  @Mock
  private SqlDbConnector childConnector1;
  @Mock
  private JdbcConnector<?> connector2;
  @Mock
  private DependencyRegistry dependencyRegistry;

  private JdbcConnectorFactory factory;
  private DbConfig1 config1;
  private DbConfig2 config2;

  @BeforeEach
  @SuppressWarnings("deprecation")
  void beforeEach() throws Exception {
    factory = new JdbcConnectorFactory(Map.of(DbConfig1.class, provider1, DbConfig2.class, provider2));
    invoke(factory, "configure", new Class<?>[] { DependencyRegistry.class }, new Object[] { dependencyRegistry });
    DbConfig1 config1Child = _DbConfig1.builder()
        .name("test1.1")
        .jdbcUrl("jdbc:test:1")
        .putProperty("key", "value")
        .build();
    config1 = _DbConfig1.builder()
        .name("test1")
        .jdbcUrl("jdbc:test:1")
        .putChild("child", config1Child)
        .build();
    config2 = _DbConfig2.builder()
        .name("test2")
        .protocol("test")
        .host("localhost")
        .build();

    when(provider1.get(config1)).thenReturn(connector1);
    when(provider1.get(config1Child)).thenReturn(childConnector1);
    when(provider2.get(config2)).thenReturn(connector2);
  }

  @Test
  void testConnector() throws Exception {
    Truth.assertThat(factory.connector(config1)).isSameInstanceAs(connector1);
    Truth.assertThat(factory.connector(config2)).isSameInstanceAs(connector2);
    verify(dependencyRegistry).register(connector1);
    verify(dependencyRegistry).register(connector2);
  }

  @Test
  void testChildConnector() throws Exception {
    Truth.assertThat(factory.connector(config1, "child")).isSameInstanceAs(childConnector1);
    verify(dependencyRegistry).register(childConnector1);
  }

  @Test
  void testMissingChildConnector() throws Exception {
    Truth.assertThat(factory.connector(config1, "missing")).isSameInstanceAs(connector1);
    verify(dependencyRegistry).register(connector1);
  }

  @Test
  void testJdbcConnector() throws Exception {
    Truth.assertThat(factory.connector(config2)).isSameInstanceAs(connector2);
    verify(connector2).init();
    verify(dependencyRegistry).register(connector2);
  }

  @Model
  interface DbConfig1 extends JdbcConfig {}

  @Model
  interface DbConfig2 extends SqlDbConfig {}

}
