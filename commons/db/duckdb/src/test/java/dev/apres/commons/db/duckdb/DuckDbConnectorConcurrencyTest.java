package dev.apres.commons.db.duckdb;

import java.nio.file.Path;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.apres.commons.concurrent.TestExecutorService;
import dev.apres.commons.test.BaseTest;
import dev.apres.commons.type.SimpleType;

class DuckDbConnectorConcurrencyTest extends BaseTest {

  @TempDir
  private Path tmp;

  private DuckDbConnector connector;

  @BeforeEach
  void beforeEach() throws Exception {
    connector = new DuckDbConnector(
        _DuckDbConfig.builder()
            .name("test")
            .path(tmp.resolve("duck.db").toString())
            .build()
    );
    connector.init();
  }

  @Test
  void testConcurrentAccess() throws Exception {
    connector.execute("create table t (a varchar)");
    TestExecutorService executor = new TestExecutorService();
    for (int i = 0; i < 100; i++) {
      executor.submit(() -> connector.execute("insert into t values ('a')"));
    }
    executor.shutdownAndWaitForTasks();
    Truth.assertThat(connector.list("select count(*) from t", reader -> reader.read(1, SimpleType.NUMBER))).containsExactly(100L);
  }

}
