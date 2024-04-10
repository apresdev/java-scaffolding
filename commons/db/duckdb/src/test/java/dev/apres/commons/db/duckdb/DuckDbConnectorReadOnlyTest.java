package dev.apres.scaffolding.db.duckdb;

import java.nio.file.Path;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.SimpleType;

class DuckDbConnectorReadOnlyTest extends BaseTest {

  @TempDir
  private Path tmp;

  private DuckDbConnector connector;

  @BeforeEach
  void beforeEach() throws Exception {
    String path = tmp.resolve("duck.db").toString();
    connector = new DuckDbConnector(_DuckDbConfig.builder()
                                        .name("test")
                                        .path(path)
                                        .build());
    connector.init();
    connector.execute("create table t (a varchar)");
    connector.execute("insert into t values ('a'),('b'),('c')");
    connector.terminate();

    connector = LogAwareSingleton.build(() -> new DuckDbConnector(_DuckDbConfig.builder()
                                                                      .name("test")
                                                                      .path(path)
                                                                      .readOnly(true)
                                                                      .build()));
    connector.init();
  }

  @Test
  void testWrite() throws Exception {
    Assertions.assertThrows(DbException.class, () -> connector.execute("insert into t values('d')"));
  }

  @Test
  void testRead() throws Exception {
    Truth.assertThat(connector.list("select * from t", reader -> reader.read(1, SimpleType.STRING))).containsExactly("a", "b", "c");
  }

}
