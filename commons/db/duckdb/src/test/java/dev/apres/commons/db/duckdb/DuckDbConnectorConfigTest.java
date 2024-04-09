package dev.apres.scaffolding.db.duckdb;

import java.time.ZoneId;
import java.util.Properties;

import com.google.common.truth.Truth;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.unit.ByteUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

class DuckDbConnectorConfigTest extends BaseTest {

  private MockedConstruction<HikariConfig> mockedConfig;

  @BeforeEach
  void beforeEach() throws Exception {
    constructionMock(HikariDataSource.class);
    mockedConfig = constructionMock(HikariConfig.class);
  }

  @Test
  void testMemoryLimit() throws Exception {
    DuckDbConnector connector = new DuckDbConnector(
        _DuckDbConfig.builder()
            .name("test")
            .memoryLimit(new UnitQuantity<>(3, ByteUnit.GIBI))
            .build()
    );
    connector.init();
    Truth.assertThat(mockedConfig.constructed()).hasSize(1);
    HikariConfig config = mockedConfig.constructed().get(0);
    verify(config).setJdbcUrl("jdbc:duckdb:");
    verify(config).setDataSourceProperties(new Properties());
    verify(config).addDataSourceProperty("memory_limit", "3.0g");
    verify(config).setConnectionInitSql("SET timeZone='" + ZoneId.systemDefault().getId() + "'");
  }

  @Test
  void testPath() throws Exception {
    DuckDbConnector connector = new DuckDbConnector(
        _DuckDbConfig.builder()
            .name("test")
            .path("test.db")
            .build()
    );
    connector.init();
    Truth.assertThat(mockedConfig.constructed()).hasSize(1);
    HikariConfig config = mockedConfig.constructed().get(0);
    verify(config).setJdbcUrl("jdbc:duckdb:test.db");
    verify(config).setDataSourceProperties(new Properties());
    verify(config).setConnectionInitSql("SET timeZone='" + ZoneId.systemDefault().getId() + "'");
  }

}
