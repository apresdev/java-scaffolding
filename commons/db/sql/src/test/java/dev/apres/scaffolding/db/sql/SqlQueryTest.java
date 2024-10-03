package dev.apres.scaffolding.db.sql;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class SqlQueryTest extends BaseTest implements TestModelObject<SqlQuery>, TestDates {

  @Override
  public InstanceWrapper<SqlQuery> instances() {
    return new InstanceWrapper<>(
        () -> new SqlQuery("SELECT * FROM table WHERE col = ?", SqlParameter.string("val")),
        new SqlQuery("SELECT * FROM table")
    );
  }

  @Test
  void testToString() throws Exception {
    Truth.assertThat(instances().instance1().toString())
        .isEqualTo("""
                   SqlQuery[
                     parameterized=SELECT * FROM table WHERE col = ?
                     parameters=[val]
                     resolved=SELECT * FROM table WHERE col = 'val'
                   ]
                              """);
  }

  @Test
  void testToStringNoParameter() throws Exception {
    Truth.assertThat(new SqlQuery("SELECT * FROM table").toString())
        .isEqualTo("SqlQuery[sql=SELECT * FROM table]");
  }

  @Test
  void testToStringParameterTypes() throws Exception {
    Truth.assertThat(new SqlQuery(
                         """
                         SELECT *
                         FROM table
                         WHERE str = ?
                         AND int = ?
                         AND bool = ?
                         AND date = ?
                         """,
                         SqlParameter.string("val"),
                         SqlParameter.number(123),
                         SqlParameter.bool(true),
                         SqlParameter.date(MOCK_ZDT)
                     ).toString()
        )
        .isEqualTo("""
                   SqlQuery[
                     parameterized=SELECT *
                   FROM table
                   WHERE str = ?
                   AND int = ?
                   AND bool = ?
                   AND date = ?

                     parameters=[val, 123, true, 2009-02-13 23:31:30.123]
                     resolved=SELECT *
                   FROM table
                   WHERE str = 'val'
                   AND int = 123
                   AND bool = true
                   AND date = '2009-02-13 23:31:30.123'

                   ]
                   """);
  }

}
