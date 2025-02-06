package dev.apres.scaffolding.db.sql;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.jdbc.StructAsObject;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.io.CloseableIterator;
import dev.apres.scaffolding.lifecycle.Dependency.Status;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.DateType;
import dev.apres.scaffolding.type.EnumType;
import dev.apres.scaffolding.type.NumberType;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.StructType.Attribute;
import dev.apres.scaffolding.type.StructType.Struct;
import dev.apres.scaffolding.type.ValueType;

public interface TestSqlDbConnector extends TestDates {

  enum SqlEnum {
    A, B
  }

  SqlDbConnector connector();

  default boolean supportsMillis() {
    return true;
  }

  default boolean supportsTimezone() {
    return true;
  }

  default boolean supportsArray() {
    return true;
  }

  default boolean supportsStruct() {
    return false;
  }

  default String rewriteType(String type) {
    return type;
  }

  default String arrayType(String type) {
    return Messages.format("{} ARRAY", rewriteType(type));
  }

  default String arrayValue(String... elements) {
    return Messages.format("ARRAY[{}]", Joiner.on(", ").join(elements));
  }

  default String structValue(String key, Object value, Object... rest) {
    StringBuilder sb = new StringBuilder();
    sb.append('{').append(key).append(':').append(value);
    for (int i = 0; i < rest.length; i += 2) {
      sb.append(',').append(rest[i]).append(':').append(rest[i + 1]);
    }
    sb.append('}');
    return sb.toString();
  }

  default String listAgg() {
    throw new UnsupportedBranchException(SimpleMessage.of("list agg function not defined for {}", this));
  }

  default String uuidType() {
    return "UUID";
  }

  default String uuidInsert() {
    return "?";
  }

  default SqlParameter<?> uuidParameter(UUID uuid) {
    return SqlParameter.uuid(uuid);
  }

  default String uuidSelect(String column) {
    return column;
  }

  @AfterEach
  default void afterEachSqlDbConnector() throws Exception {
    connector().execute("DROP TABLE IF EXISTS t");
    connector().terminate();
  }

  @ParameterizedTest(name = "{0} -> {2}")
  @MethodSource("types")
  default void testReadTypes(String sqlType, List<SqlParameter<?>> parameters, ValueType javaType, Iterable<Object> expected) throws Exception {
    connector().execute(Messages.format("CREATE TABLE t (id INT, a {})", rewriteType(sqlType)));
    SqlInsertQuery insert = new SqlInsertQuery("t");
    AtomicInteger id = new AtomicInteger();
    parameters.forEach(v -> insert.add(SqlParameter.number(id.incrementAndGet()), v));
    connector().execute(insert.query());
    List<Object> records = connector().list("SELECT a FROM t ORDER BY a IS NULL, a", reader -> new SqlRecord(reader.read("a", javaType)));
    Truth.assertThat(records).containsExactlyElementsIn(expected);
  }

  @Test
  default void testMillis() throws Exception {
    testConditional(
        supportsMillis(),
        rewriteType("TIMESTAMP"),
        SqlParameter.timestamp(MOCK_ZDT),
        reader -> reader.read("a", SimpleType.DATE_TIME),
        List.of(MOCK_ZDT)
    );
  }

  @Test
  default void testTimestampTimeZone() throws Exception {
    testConditional(
        supportsTimezone(),
        rewriteType("TIMESTAMP WITH TIME ZONE"),
        SqlParameter.timestamp(MOCK_ZDT),
        reader -> reader.read("a", DateType.ZONED_DATE_TIME),
        List.of(MOCK_ZDT)
    );
  }

  @Test
  default void testTimeWithTimeZone() throws Exception {
    testConditional(
        supportsTimezone(),
        rewriteType("TIME WITH TIME ZONE"),
        SqlParameter.time(LocalTime.from(MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS))),
        reader -> LocalTime.from(reader.read("a", DateType.TIME)),
        List.of(LocalTime.from(MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS)))
    );
  }

  @SuppressWarnings("unchecked")
  @Test
  default void testArray() throws Exception {
    if (supportsArray()) {
      connector().execute(Messages.format("CREATE TABLE t (id INT, a {})", arrayType("VARCHAR(20)")));
      connector().execute(Messages.format("INSERT INTO t VALUES (1, {})", arrayValue("'a'", "'b'", "'c'")));
      List<Object> records = connector().list("SELECT a FROM t", reader -> reader.read("a", new ArrayType(SimpleType.STRING)));
      Truth.assertThat(records).hasSize(1);
      Truth.assertThat((Collection<String>) records.get(0)).containsExactly("a", "b", "c");
    }
  }

  @SuppressWarnings("unchecked")
  @Test
  default void testNullArray() throws Exception {
    if (supportsArray()) {
      connector().execute(Messages.format("CREATE TABLE t (id INT, a {})", arrayType("VARCHAR(20)")));
      connector().execute("INSERT INTO t VALUES (1, NULL)");
      List<Object> records = connector().list("SELECT a FROM t", reader -> reader.read("a", new ArrayType(SimpleType.STRING)));
      Truth.assertThat(records).hasSize(1);
      Truth.assertThat((Collection<String>) records.get(0)).isEmpty();
    }
  }

  @Test
  default void testStruct() throws Exception {
    StructType struct = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    testConditional(
        supportsStruct(),
        "VARCHAR(20)",
        SqlParameter.string("a"),
        Messages.format("SELECT {} AS s FROM t", structValue("'a'", "a", "'b'", "1")),
        reader -> reader.read("s", struct),
        List.of(new Struct(struct, List.of("a", 1)))
    );
  }

  @Test
  default void testStructKeyCase() throws Exception {
    StructType struct = new StructType(new Attribute("abCd", SimpleType.STRING), new Attribute("b", NumberType.INT));
    testConditional(
        supportsStruct(),
        "VARCHAR(20)",
        SqlParameter.string("a"),
        Messages.format("SELECT {} AS s FROM t", structValue("'ab_cd'", "a", "'b'", "1")),
        reader -> reader.read("s", struct),
        List.of(new Struct(struct, List.of("a", 1)))
    );
  }

  @Test
  default void testBadStruct() throws Exception {
    connector().execute("CREATE TABLE t (a VARCHAR(20))");
    SqlInsertQuery insert = new SqlInsertQuery("t");
    insert.add(SqlParameter.string("a"));
    connector().execute(insert.query());
    Assertions.assertThrows(DbException.class, () -> connector().list(
        "SELECT a FROM t",
        reader -> reader.read("a", new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT)))
    ));
  }

  @Test
  default void testNullStruct() throws Exception {
    StructType struct = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    testConditional(
        supportsStruct(),
        "VARCHAR(20)",
        SqlParameter.string("a"),
        "SELECT NULL AS s FROM t",
        reader -> reader.read("s", struct),
        Lists.newArrayList((Object) null)
    );
  }

  @Test
  default void testStructAsObject() throws Exception {
    StructType struct = new StructType(new Attribute("k1", SimpleType.STRING), new Attribute("k2", NumberType.INT));
    ObjectType pojo = new ObjectType(MyStructPojo.class);
    ValueType obj = new StructAsObject(struct, pojo);
    testConditional(
        supportsStruct(),
        "VARCHAR(20)",
        SqlParameter.string("a"),
        Messages.format("SELECT {} AS s FROM t", structValue("'k1'", "a", "'k2'", "1")),
        reader -> reader.read("s", obj),
        List.of(new MyStructPojo("a", 1))
    );
  }

  @Test
  default void testStructWithArrayAsObject() throws Exception {
    if (supportsStruct()) {
      connector().execute("CREATE TABLE t (a VARCHAR(20), b VARCHAR(20), c INTEGER)");
      SqlInsertQuery insert = new SqlInsertQuery("t");
      insert.add(SqlParameter.string("a"), SqlParameter.string("b1"), SqlParameter.string("1"));
      insert.add(SqlParameter.string("a"), SqlParameter.string("b2"), SqlParameter.string("2"));
      connector().execute(insert.query());

      StructType innerStruct = new StructType(new Attribute("k1", SimpleType.STRING), new Attribute("k2", NumberType.INT));
      ObjectType innerPojo = new ObjectType(MyStructPojo.class);
      StructType struct = new StructType(
          new Attribute("str", SimpleType.STRING),
          new Attribute("pojos", new ArrayType(new StructAsObject(innerStruct, innerPojo)))
      );
      ObjectType pojo = new ObjectType(MyStructWithArrayPojo.class);
      ValueType obj = new StructAsObject(struct, pojo);
      List<Object> records = connector().list(
          Messages.format(
              """
              SELECT {}
              FROM (
                SELECT
                  a,
                  {}({}) AS pojos
                FROM t
                GROUP BY a
              ) sub
              """,
              structValue("'str'", "a", "'pojos'", "pojos"),
              listAgg(),
              structValue("'k1'", "b", "'k2'", "c")
          ),
          reader -> reader.read(1, obj)
      );
      Truth.assertThat(records).containsExactly(
          new MyStructWithArrayPojo("a", List.of(new MyStructPojo("b1", 1), new MyStructPojo("b2", 2)))
      );
    }
  }

  @Test
  default void testStructWithNestedStructAsObject() throws Exception {
    StructType nestedStruct = new StructType(new Attribute("k1", SimpleType.STRING), new Attribute("k2", NumberType.INT));
    ObjectType nestedPojo = new ObjectType(MyStructPojo.class);
    StructType struct = new StructType(new Attribute("pojo", new StructAsObject(nestedStruct, nestedPojo)));
    ObjectType pojo = new ObjectType(MyNestedStruct.class);
    ValueType obj = new StructAsObject(struct, pojo);
    testConditional(
        supportsStruct(),
        "VARCHAR(20)",
        SqlParameter.string("a"),
        Messages.format("SELECT {} AS s FROM t", structValue("'pojo'", structValue("'k1'", "a", "'k2'", "1"))),
        reader -> reader.read("s", obj),
        List.of(new MyNestedStruct(new MyStructPojo("a", 1)))
    );
  }

  @Test
  default void testQueryMultipleColumns() throws Exception {
    connector().execute(Messages.format(
                            "CREATE TABLE t (a {}, b {}, c {}, d {})",
                            rewriteType("VARCHAR(20)"),
                            rewriteType("INTEGER"),
                            rewriteType("BOOLEAN"),
                            rewriteType("TIMESTAMP")
                        )
    );
    SqlInsertQuery insert = new SqlInsertQuery("t");
    insert.add(
        SqlParameter.string("a"),
        SqlParameter.number(1),
        SqlParameter.bool(true),
        SqlParameter.timestamp(MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS))
    );
    connector().execute(insert.query());
    int records = 0;
    try (
        CloseableIterator<MyRecord> it = connector().query(
            "SELECT * FROM t",
            reader -> new MyRecord(
                reader.read("a", SimpleType.STRING),
                reader.read("b", SimpleType.NUMBER),
                reader.read("c", SimpleType.BOOLEAN),
                reader.read("d", DateType.ZONED_DATE_TIME)
            )
        )
    ) {
      while (it.hasNext()) {
        Truth.assertThat(it.next()).isEqualTo(new MyRecord("a", 1, true, MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS)));
        records++;
      }
    }
    Truth.assertThat(records).isEqualTo(1);
  }

  @Test
  default void testReadMissingColumn() throws Exception {
    connector().execute("CREATE TABLE t (a VARCHAR(20))");
    SqlInsertQuery insert = new SqlInsertQuery("t");
    insert.add(SqlParameter.string("a"));
    connector().execute(insert.query());
    Assertions.assertThrows(DbException.class, () -> connector().list("SELECT * FROM t", reader -> reader.read("b", SimpleType.STRING)));
  }

  @Test
  default void testSqlInjection() throws Exception {
    connector().execute("CREATE TABLE t (a VARCHAR(20))");
    SqlInsertQuery insert = new SqlInsertQuery("t");
    insert.add(SqlParameter.string("a"));
    connector().execute(insert.query());
    List<Object> records = connector().list(
        new SqlQuery("SELECT * FROM t WHERE a = ?", SqlParameter.string("a'; DROP TABLE t;")),
        reader -> reader.read("a", SimpleType.STRING)
    );
    Truth.assertThat(records).isEmpty();

    records = connector().list(
        new SqlQuery("SELECT * FROM t WHERE a = ?", SqlParameter.string("a")),
        reader -> reader.read("a", SimpleType.STRING)
    );
    Truth.assertThat(records).containsExactly("a");
  }

  @Test
  default void testUuid() throws Exception {
    connector().execute(Messages.format("CREATE TABLE t (a {})", uuidType()));
    UUID uuid1 = UUID.randomUUID();
    UUID uuid2 = UUID.randomUUID();
    connector().execute(new SqlQuery(
        Messages.format("INSERT INTO t VALUES ({}), ({})", uuidInsert(), uuidInsert()),
        uuidParameter(uuid1),
        uuidParameter(uuid2)
    ));
    List<Object> records = connector().list(
        Messages.format("SELECT {} AS a FROM t", uuidSelect("a")),
        reader -> new SqlRecord(reader.read(1, SimpleType.UUID))
    );
    Truth.assertThat(records).containsExactly(new SqlRecord(uuid1), new SqlRecord(uuid2));
  }

  @Test
  default void testEnum() throws Exception {
    connector().execute(Messages.format("CREATE TABLE t (a VARCHAR(20))"));
    SqlInsertQuery insert = new SqlInsertQuery("t");
    insert.add(SqlParameter.string("a"));
    insert.add(SqlParameter.string("b"));
    connector().execute(insert.query());
    List<Object> records = connector().list(
        "SELECT a FROM t",
        reader -> new SqlRecord(reader.read(1, new EnumType<>(SqlEnum.class)))
    );
    Truth.assertThat(records).containsExactly(new SqlRecord(SqlEnum.A), new SqlRecord(SqlEnum.B));
  }

  @Test
  default void testCheck() throws Exception {
    Status status = connector().check();
    Truth.assertThat(status.healthy()).isTrue();
    Truth.assertThat(status.implementation()).isEqualTo(connector().getClass());
    Truth.assertThat(status.name()).isEqualTo("test");
    Truth.assertThat(status.message()).isNull();
    Truth.assertThat(status.error()).isNull();
  }

  private void testConditional(
      boolean condition,
      String type,
      SqlParameter<?> param,
      SqlRecordBuilder<?> builder,
      Iterable<Object> expected
  ) throws Exception {
    testConditional(condition, type, param, "SELECT a FROM t", builder, expected);
  }

  private void testConditional(
      boolean condition,
      String type,
      SqlParameter<?> param,
      String query,
      SqlRecordBuilder<?> builder,
      Iterable<Object> expected
  ) throws Exception {
    if (condition) {
      connector().execute(Messages.format("CREATE TABLE t (a {})", type));
      SqlInsertQuery insert = new SqlInsertQuery("t");
      insert.add(param);
      connector().execute(insert.query());
      List<Object> records = connector().list(query, builder);
      Truth.assertThat(records).containsExactlyElementsIn(expected);
    }
  }

  static Stream<Arguments> types() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(
            "VARCHAR(20)",
            List.of(SqlParameter.string("a"), SqlParameter.string("b"), SqlParameter.string(null)),
            SimpleType.STRING,
            List.of(
                new SqlRecord("a"),
                new SqlRecord("b"),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "VARCHAR(20)",
            List.of(SqlParameter.object("a"), SqlParameter.object("b"), SqlParameter.object(null)),
            SimpleType.STRING,
            List.of(
                new SqlRecord("a"),
                new SqlRecord("b"),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "BOOLEAN",
            List.of(SqlParameter.bool(true), SqlParameter.bool(false), SqlParameter.bool(null)),
            SimpleType.BOOLEAN,
            List.of(
                new SqlRecord(true),
                new SqlRecord(false),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "INTEGER",
            List.of(SqlParameter.object(1), SqlParameter.object(2), SqlParameter.object(null)),
            SimpleType.NUMBER,
            List.of(
                new SqlRecord(1),
                new SqlRecord(2),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "TIMESTAMP",
            List.of(SqlParameter.object(MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS)), SqlParameter.object(null)),
            DateType.ZONED_DATE_TIME,
            List.of(
                new SqlRecord(MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS)),
                new SqlRecord(null)
            )
        ))

        // numeric types
        .add(Arguments.of(
            "INTEGER",
            List.of(SqlParameter.object(1), SqlParameter.object(2), SqlParameter.object(null)),
            NumberType.INT,
            List.of(
                new SqlRecord(1),
                new SqlRecord(2),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "INTEGER",
            List.of(SqlParameter.object(1), SqlParameter.object(2), SqlParameter.object(null)),
            NumberType.LONG,
            List.of(
                new SqlRecord(1L),
                new SqlRecord(2L),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "REAL",
            List.of(SqlParameter.object(1.2f), SqlParameter.object(3.4f), SqlParameter.object(null)),
            NumberType.FLOAT,
            List.of(
                new SqlRecord(1.2f),
                new SqlRecord(3.4f),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "DOUBLE PRECISION",
            List.of(SqlParameter.object(1.2), SqlParameter.object(3.4), SqlParameter.object(null)),
            NumberType.DOUBLE,
            List.of(
                new SqlRecord(1.2),
                new SqlRecord(3.4),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "DOUBLE PRECISION",
            List.of(SqlParameter.object(1.2), SqlParameter.object(3.4), SqlParameter.object(null)),
            NumberType.BIG_DECIMAL,
            List.of(
                new SqlRecord(BigDecimal.valueOf(1.2)),
                new SqlRecord(BigDecimal.valueOf(3.4)),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "SMALLINT",
            List.of(SqlParameter.object((short) 1), SqlParameter.object((short) 2), SqlParameter.object(null)),
            NumberType.SHORT,
            List.of(
                new SqlRecord((short) 1),
                new SqlRecord((short) 2),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "BIGINT",
            List.of(SqlParameter.object(Long.MAX_VALUE), SqlParameter.object(Long.MIN_VALUE), SqlParameter.object(null)),
            NumberType.LONG,
            List.of(
                new SqlRecord(Long.MAX_VALUE),
                new SqlRecord(Long.MIN_VALUE),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "NUMERIC(32)",
            List.of(
                SqlParameter.object(BigInteger.valueOf(Long.MAX_VALUE)),
                SqlParameter.object(BigInteger.valueOf(Long.MIN_VALUE)),
                SqlParameter.object(null)
            ),
            NumberType.BIG_INTEGER,
            List.of(
                new SqlRecord(BigInteger.valueOf(Long.MAX_VALUE)),
                new SqlRecord(BigInteger.valueOf(Long.MIN_VALUE)),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "DECIMAL(11, 10)",
            List.of(SqlParameter.object(BigDecimal.valueOf(1.234_567_89)), SqlParameter.object(null)),
            NumberType.BIG_DECIMAL,
            List.of(
                new SqlRecord(BigDecimal.valueOf(1.234_567_89)),
                new SqlRecord(null)
            )
        ))

        // date types
        .add(Arguments.of(
            "DATE",
            List.of(SqlParameter.date(LocalDate.of(2009, 2, 13)), SqlParameter.date(null)),
            DateType.DATE,
            List.of(
                new SqlRecord(LocalDate.of(2009, 2, 13)),
                new SqlRecord(null)
            )
        ))
        .add(Arguments.of(
            "TIME",
            List.of(SqlParameter.time(LocalTime.of(23, 31, 30, 0)), SqlParameter.time(null)),
            DateType.TIME,
            List.of(
                new SqlRecord(LocalTime.of(23, 31, 30, 0)),
                new SqlRecord(null)
            )
        ))
        .build();
  }

  record SqlRecord(Object a) {

    @Override
    public boolean equals(Object obj) {
      if (this == obj) {
        return true;
      }
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      SqlRecord sqlRecord = (SqlRecord) obj;
      if (a instanceof BigDecimal n1 && sqlRecord.a() instanceof BigDecimal n2) {
        return n1.compareTo(n2) == 0;
      }
      return Objects.equals(a, sqlRecord.a());
    }

    @Override
    public int hashCode() {
      return Objects.hash(a);
    }

    @Override
    public String toString() {
      return String.valueOf(a);
    }

  }

  record MyRecord(String str, Number num, Boolean bool, TemporalAccessor date) {}

  record MyStructPojo(String k1, int k2) {}

  record MyStructWithArrayPojo(String str, List<MyStructPojo> pojos) {}

  record MyNestedStruct(MyStructPojo pojo) {}

}
