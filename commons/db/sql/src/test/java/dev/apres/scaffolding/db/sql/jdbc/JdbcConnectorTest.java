package dev.apres.scaffolding.db.sql.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Properties;
import javax.sql.DataSource;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.ttddyy.dsproxy.listener.ChainListener;
import net.ttddyy.dsproxy.listener.CompositeMethodListener;
import net.ttddyy.dsproxy.proxy.ProxyConfig;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import net.ttddyy.observation.tracing.DataSourceObservationListener;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql._TestSqlConfig;
import dev.apres.scaffolding.db.sql.hsqldb.HsqlDbConfig;
import dev.apres.scaffolding.db.sql.hsqldb.HsqlDbConnectorProvider_Factory;
import dev.apres.scaffolding.db.sql.hsqldb._HsqlDbConfig;
import dev.apres.scaffolding.lifecycle.Dependency.Status;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.type.SimpleType;

class JdbcConnectorTest extends BaseJdbcConnectorTest<HsqlDbConfig> {

  private JdbcConnector<?> connector;

  @BeforeEach
  void beforeEach() throws Exception {
    connector = connector(HsqlDbConnectorProvider_Factory.newInstance(), _HsqlDbConfig.builder().name("test").build());
  }

  @Override
  public SqlDbConnector connector() {
    return connector;
  }

  @Test
  void testExecuteError() throws Exception {
    Assertions.assertThrows(DbException.class, () -> connector.execute("bad SQL"));
  }

  @Test
  void testQueryError() throws Exception {
    Assertions.assertThrows(DbException.class, () -> connector.query("bad SQL", r -> r.read(1, SimpleType.STRING)).hasNext());
  }

  @Test
  void testInit() throws Exception {
    setField(connector, JdbcConfig.class, _TestSqlConfig.builder()
        .name("test")
        .protocol("testql")
        .host("localhost")
        .maxPoolSize(50)
        .minIdle(10)
        .initSql("SET mode='test'")
        .putProperty("k", "v")
        .build());
    List<HikariConfig> configs = constructionMock(HikariConfig.class).constructed();
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    constructionMock(HikariDataSource.class, (instance, context) -> {
      when(instance.getConnection()).thenReturn(connection);
      when(connection.prepareStatement(anyString())).thenReturn(statement);
    });
    connector.init();
    Truth.assertThat(configs).hasSize(1);
    HikariConfig config = configs.get(0);
    verify(config).setJdbcUrl("jdbc:testql://localhost");
    Properties properties = new Properties();
    properties.put("k", "v");
    verify(config).setDataSourceProperties(properties);
    verify(config).setMaximumPoolSize(50);
    verify(config).setMinimumIdle(10);
    verify(config).setLeakDetectionThreshold(60_000L);
    verify(config).setPoolName("test");
    verify(config).setConnectionInitSql("SET mode='test'");
  }

  @Test
  void testInitWithUsernameAndPassword() throws Exception {
    setField(connector, JdbcConfig.class, _TestSqlConfig.builder()
        .name("test")
        .protocol("testql")
        .host("localhost")
        .username("test")
        .password("secret")
        .build());
    List<HikariConfig> configs = constructionMock(HikariConfig.class).constructed();
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    constructionMock(HikariDataSource.class, (instance, context) -> {
      when(instance.getConnection()).thenReturn(connection);
      when(connection.prepareStatement(anyString())).thenReturn(statement);
    });
    connector.init();
    Truth.assertThat(configs).hasSize(1);
    HikariConfig config = configs.get(0);
    verify(config).setUsername("test");
    verify(config).setPassword("secret");
  }

  @Test
  void testInitTracing() throws Exception {
    DataSource ds = getField(connector, DataSource.class);
    Truth.assertThat(ds).isInstanceOf(ProxyDataSource.class);
    ProxyDataSource proxyDataSource = (ProxyDataSource) ds;
    Truth.assertThat(proxyDataSource.getDataSource()).isInstanceOf(HikariDataSource.class);
    ProxyConfig proxyConfig = getField(proxyDataSource, ProxyConfig.class);

    ChainListener queryListener = proxyConfig.getQueryListener();
    Truth.assertThat(queryListener.getListeners()).hasSize(1);
    Truth.assertThat(queryListener.getListeners().get(0)).isInstanceOf(DataSourceObservationListener.class);

    CompositeMethodListener methodListener = proxyConfig.getMethodListener();
    Truth.assertThat(methodListener.getListeners()).hasSize(1);
    Truth.assertThat(methodListener.getListeners().get(0)).isInstanceOf(DataSourceObservationListener.class);

    Truth.assertThat(proxyConfig.isResultSetProxyEnabled()).isTrue();
  }

  @Test
  void testInitWithoutTracing() throws Exception {
    afterEachJacksonPolymorphism();
    connector = LogAwareSingleton.build(() -> {
      BaseJdbcConnectorProvider<HsqlDbConfig> provider = HsqlDbConnectorProvider_Factory.newInstance();
      provider.configure(terminator, null, DaggerBaseJdbcConnectorTest_JacksonComponent.create().converter());
      return (JdbcConnector<?>) provider.provide(_HsqlDbConfig.builder().name("test").build());
    });
    connector.init();
    DataSource ds = getField(connector, DataSource.class);
    Truth.assertThat(ds).isInstanceOf(HikariDataSource.class);
  }

  @Test
  void testTerminateNotInitialized() throws Exception {
    afterEachJacksonPolymorphism();
    connector = LogAwareSingleton.build(() -> {
      BaseJdbcConnectorProvider<HsqlDbConfig> provider = HsqlDbConnectorProvider_Factory.newInstance();
      configure(provider);
      return (JdbcConnector<?>) provider.provide(_HsqlDbConfig.builder().name("test").build());
    });
    Assertions.assertDoesNotThrow(() -> connector.terminate());
    connector.init();
  }

  @Test
  void testQuery() throws Exception {
    createTableAndInsert();
    List<String> records = Lists.newArrayList();
    connector.query(
        "SELECT * FROM t",
        r -> r.read(1, SimpleType.STRING),
        r -> records.add((String) r)
    );
    Truth.assertThat(records).containsExactly("a", "b", "c");
  }

  @Test
  void testCountTable() throws Exception {
    createTableAndInsert();
    Truth.assertThat(connector.count("t")).isEqualTo(3L);
  }

  @Test
  void testCountQuery() throws Exception {
    createTableAndInsert();
    Truth.assertThat(connector.count(new SqlQuery("SELECT count(*) FROM t WHERE a > ?", SqlParameter.string("a")))).isEqualTo(2L);
  }

  @Test
  void testGetOne() throws Exception {
    createTableAndInsert();
    Truth.assertThat((String) connector.get(
        new SqlQuery("SELECT * FROM t WHERE a = ?", SqlParameter.string("a")),
        r -> r.read(1, SimpleType.STRING)
    )).isEqualTo("a");
  }

  @Test
  void testGetOneNotParameterized() throws Exception {
    createTableAndInsert();
    Truth.assertThat((String) connector.get(
        "SELECT * FROM t WHERE a = 'a'",
        r -> r.read(1, SimpleType.STRING)
    )).isEqualTo("a");
  }

  @Test
  void testGetMultiple() throws Exception {
    createTableAndInsert();
    DbException ex = Assertions.assertThrows(DbException.class, () -> connector.get(
        "SELECT * FROM t",
        r -> r.read(1, SimpleType.STRING)
    ));
    Truth.assertThat(ex).hasMessageThat().startsWith("Multiple records found for query");
  }

  @Test
  void testGetNone() throws Exception {
    createTableAndInsert();
    DbException ex = Assertions.assertThrows(DbException.class, () -> connector.get(
        new SqlQuery("SELECT * FROM t WHERE a = ?", SqlParameter.string("x")),
        r -> r.read(1, SimpleType.STRING)
    ));
    Truth.assertThat(ex).hasMessageThat().startsWith("No records found for query");
  }

  @Test
  void testExecuteWithInitQueries() throws Exception {
    createTableAndInsert();
    connector.execute(
        new SqlQuery("INSERT INTO copy SELECT * FROM t"),
        List.of(
            "INSERT INTO t VALUES('d'),('e')",
            "CREATE TABLE copy (a VARCHAR(20))"
        )
    );
    List<String> records = connector.list("SELECT * FROM copy", r -> r.read(1, SimpleType.STRING));
    Truth.assertThat(records).containsExactly("a", "b", "c", "d", "e");
  }

  @Test
  void testExecuteWithInitQueriesInitQueryError() throws Exception {
    createTableAndInsert();
    DbException ex = Assertions.assertThrows(DbException.class, () -> connector.execute(
        new SqlQuery("INSERT INTO copy SELECT * FROM t"),
        List.of(
            "INSERT INTO t VALUES('d'),('e')",
            "bad SQL"
        )
    ));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error executing bad SQL");
  }

  @Test
  void testExecuteWithInitQueriesError() throws Exception {
    createTableAndInsert();
    DbException ex = Assertions.assertThrows(DbException.class, () -> connector.execute(
        new SqlQuery("bad SQL"),
        List.of(
            "INSERT INTO t VALUES('d'),('e')"
        )
    ));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error executing SqlQuery[sql=bad SQL]");
  }

  @Test
  void testCheckBadQuery() throws Exception {
    afterEachJacksonPolymorphism();
    connector = LogAwareSingleton.build(() -> {
      BaseJdbcConnectorProvider<HsqlDbConfig> provider = HsqlDbConnectorProvider_Factory.newInstance();
      configure(provider);
      return (JdbcConnector<?>) provider.provide(_HsqlDbConfig.builder().name("test").dependencyCheckSql("bad SQL").build());
    });
    connector.init();
    Status status = connector.check();
    Truth.assertThat(status.healthy()).isFalse();
    Truth.assertThat(status.implementation()).isEqualTo(connector.getClass());
    Truth.assertThat(status.name()).isEqualTo("test");
    Truth.assertThat(status.message()).isEqualTo("Error executing test SQL: bad SQL");
    Truth.assertThat(status.error()).isInstanceOf(DbException.class);
  }

  @Test
  void testCheckNoRecords() throws Exception {
    afterEachJacksonPolymorphism();
    connector = LogAwareSingleton.build(() -> {
      BaseJdbcConnectorProvider<HsqlDbConfig> provider = HsqlDbConnectorProvider_Factory.newInstance();
      configure(provider);
      return (JdbcConnector<?>) provider.provide(_HsqlDbConfig.builder()
                                                     .name("test")
                                                     .dependencyCheckSql("SELECT 1 FROM INFORMATION_SCHEMA.SYSTEM_USERS WHERE 1 = 0")
                                                     .build());
    });
    connector.init();
    Status status = connector.check();
    Truth.assertThat(status.healthy()).isFalse();
    Truth.assertThat(status.implementation()).isEqualTo(connector.getClass());
    Truth.assertThat(status.name()).isEqualTo("test");
    Truth.assertThat(status.message())
        .isEqualTo("DB returned no records for the test SQL query: SELECT 1 FROM INFORMATION_SCHEMA.SYSTEM_USERS WHERE 1 = 0");
    Truth.assertThat(status.error()).isNull();
  }

  private void createTableAndInsert() {
    connector.execute("CREATE TABLE t (a VARCHAR(20))");
    connector.execute("INSERT INTO t VALUES ('a'),('b'),('c')");
  }

}
