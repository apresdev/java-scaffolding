package dev.apres.scaffolding.db.sql;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;

class SqlInsertQueryTest extends BaseTest {

  @Test
  void testInsertTable() throws Exception {
    SqlInsertQuery insert = new SqlInsertQuery("table");
    testInsertTable(insert, "table");
  }

  @Test
  void testInsertSchemaTable() throws Exception {
    SqlInsertQuery insert = new SqlInsertQuery("schema", "table");
    testInsertTable(insert, "schema.table");
  }

  @Test
  void testInsertMultiple() throws Exception {
    SqlInsertQuery insert = new SqlInsertQuery("table");
    testInsertTable(insert, "table");
    testInsertTable(insert, "table");
    testInsertTable(insert, "table");
  }

  private void testInsertTable(SqlInsertQuery insert, String table) throws Exception {
    SqlParameter<?> s1 = SqlParameter.string("a");
    SqlParameter<?> s2 = SqlParameter.string("b");
    SqlParameter<?> s3 = SqlParameter.string("c");
    SqlParameter<?> n1 = SqlParameter.number(1);
    SqlParameter<?> n2 = SqlParameter.number(2);
    SqlParameter<?> n3 = SqlParameter.number(3);

    insert.add(s1, n1);
    insert.add(s2, n2);
    insert.add(s3, n3);
    SqlQuery query = insert.query();
    Truth.assertThat(query.sql()).isEqualTo(Messages.format("INSERT INTO {} VALUES (?,?),(?,?),(?,?)", table));
    Truth.assertThat(query.parameters()).containsExactly(s1, n1, s2, n2, s3, n3).inOrder();
  }

}
