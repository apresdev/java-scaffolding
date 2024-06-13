package dev.apres.scaffolding.db.generator;

import java.util.List;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableSet;
import org.immutables.processor.ProxyProcessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.generator.annotproc.TestAnnotationProcessor;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.generator.ModelProcessor;
import dev.apres.scaffolding.test.BaseTest;

class SqlRecordProcessorTest extends BaseTest implements TestAnnotationProcessor {

  @Test
  void testSqlRecord() throws Exception {
    compile(
        javaFile("MyRecord", """
                             package dev.apres.scaffolding.db.generator.test;

                             import dev.apres.scaffolding.db.sql.SqlRecord;
                             import dev.apres.scaffolding.model.annotation.Model;

                             @Model
                             @SqlRecord
                             public interface MyRecord {
                               String string();
                               int num();
                               boolean flag();
                             }
                             """),
        List.of(new SqlRecordProcessor(), new ModelProcessor(), new ProxyProcessor())
    ).compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyRecord_SqlRecordBuilder",
            Messages.format(
                """
                package dev.apres.scaffolding.db.generator.test;

                import com.google.common.base.Joiner;
                import com.google.common.collect.ImmutableList;
                import dev.apres.scaffolding.db.sql.SqlRecordReader;
                import dev.apres.scaffolding.type.NumberType;
                import dev.apres.scaffolding.type.SimpleType;
                import dev.apres.scaffolding.type.StructType;
                import java.lang.String;
                import java.sql.SQLException;
                import java.util.List;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.db.generator.test.MyRecord",
                  "dev.apres.scaffolding.db.generator.SqlRecordProcessor"
                })
                public final class _MyRecord_SqlRecordBuilder {

                  private static final List<String> COLUMN_NAMES = ImmutableList.<String>builder()
                    .add("string")
                    .add("num")
                    .add("flag")
                    .build();

                  private static final StructType STRUCT = new StructType(
                    new StructType.Attribute("flag", SimpleType.BOOLEAN),
                    new StructType.Attribute("num", NumberType.INT),
                    new StructType.Attribute("string", SimpleType.STRING)
                  );

                  {}

                  public static MyRecord buildByName(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .string(reader.read("string", SimpleType.STRING))
                      .num(reader.read("num", NumberType.INT))
                      .flag(reader.read("flag", SimpleType.BOOLEAN))
                      .build();
                  }

                  public static MyRecord buildByIndex(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .string(reader.read(1, SimpleType.STRING))
                      .num(reader.read(2, NumberType.INT))
                      .flag(reader.read(3, SimpleType.BOOLEAN))
                      .build();
                  }
                }
                """, accessors())
        ));
  }

  @Test
  void testSqlRecordModelProperty() throws Exception {
    compile(
        javaFile("MyRecord", """
                             package dev.apres.scaffolding.db.generator.test;

                             import dev.apres.scaffolding.db.sql.SqlRecord;
                             import dev.apres.scaffolding.model.annotation.Model;

                             @Model
                             @SqlRecord
                             public interface MyRecord {
                               String string();
                               @Model.Property(name = "myInt")
                               int num();
                               @Model.Ignore
                               default boolean flag() {
                                 return true;
                               }
                               default void noReturn() {
                                 // no-op
                               }
                               default String withArg(String arg) {
                                 return arg;
                               }
                               @Model.ToString
                               default String stringValue() {
                                 return string();
                               }
                             }
                             """),
        List.of(new SqlRecordProcessor(), new ModelProcessor(), new ProxyProcessor())
    ).compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyRecord_SqlRecordBuilder",
            Messages.format(
                """
                package dev.apres.scaffolding.db.generator.test;

                import com.google.common.base.Joiner;
                import com.google.common.collect.ImmutableList;
                import dev.apres.scaffolding.db.sql.SqlRecordReader;
                import dev.apres.scaffolding.type.NumberType;
                import dev.apres.scaffolding.type.SimpleType;
                import dev.apres.scaffolding.type.StructType;
                import java.lang.String;
                import java.sql.SQLException;
                import java.util.List;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.db.generator.test.MyRecord",
                  "dev.apres.scaffolding.db.generator.SqlRecordProcessor"
                })
                public final class _MyRecord_SqlRecordBuilder {

                  private static final List<String> COLUMN_NAMES = ImmutableList.<String>builder()
                    .add("string")
                    .add("my_int")
                    .build();

                  private static final StructType STRUCT = new StructType(
                    new StructType.Attribute("myInt", NumberType.INT),
                    new StructType.Attribute("string", SimpleType.STRING)
                  );

                  {}

                  public static MyRecord buildByName(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .string(reader.read("string", SimpleType.STRING))
                      .num(reader.read("my_int", NumberType.INT))
                      .build();
                  }

                  public static MyRecord buildByIndex(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .string(reader.read(1, SimpleType.STRING))
                      .num(reader.read(2, NumberType.INT))
                      .build();
                  }
                }
                """, accessors())
        ));
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("types")
  void testSqlRecordDataTypes(List<String> toImportInModel, String type, List<String> toImportInBuilder, String valueType) throws Exception {
    compile(
        javaFile(
            "MyRecord",
            Messages.format(
                """
                package dev.apres.scaffolding.db.generator.test;

                {}
                import dev.apres.scaffolding.db.sql.SqlRecord;
                import dev.apres.scaffolding.model.annotation.Model;

                @Model
                @SqlRecord
                public interface MyRecord {
                  {} value();
                }
                """,
                imports(toImportInModel), type
            )
        ),
        List.of(new SqlRecordProcessor(), new ModelProcessor(), new ProxyProcessor())
    ).compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyRecord_SqlRecordBuilder",
            Messages.format(
                """
                package dev.apres.scaffolding.db.generator.test;

                {}

                @Generated({
                  "dev.apres.scaffolding.db.generator.test.MyRecord",
                  "dev.apres.scaffolding.db.generator.SqlRecordProcessor"
                })
                public final class _MyRecord_SqlRecordBuilder {

                  private static final List<String> COLUMN_NAMES = ImmutableList.<String>builder()
                    .add("value")
                    .build();

                  private static final StructType STRUCT = new StructType(
                    new StructType.Attribute("value", {})
                  );

                  {}

                  public static MyRecord buildByName(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .value(reader.read("value", {}))
                      .build();
                  }

                  public static MyRecord buildByIndex(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .value(reader.read(1, {}))
                      .build();
                  }
                }
                """,
                imports(ImmutableSet.<String>builder()
                            .addAll(toImportInBuilder)
                            .add("com.google.common.base.Joiner")
                            .add("com.google.common.collect.ImmutableList")
                            .add("dev.apres.scaffolding.db.sql.SqlRecordReader")
                            .add("dev.apres.scaffolding.type.StructType")
                            .add("java.lang.String")
                            .add("java.sql.SQLException")
                            .add("java.util.List")
                            .add("javax.annotation.processing.Generated")
                            .build()),
                valueType,
                accessors(),
                valueType, valueType
            )
        ));
  }

  @Test
  void testSqlRecordEnumType() throws Exception {
    compile(
        List.of(
            javaFile("MyEnum", """
                               package dev.apres.scaffolding.db.generator.test;

                               public enum MyEnum {
                                 ENUM_1, ENUM_2
                               }
                               """),
            javaFile("MyRecord", """
                                 package dev.apres.scaffolding.db.generator.test;

                                 import dev.apres.scaffolding.db.sql.SqlRecord;
                                 import dev.apres.scaffolding.model.annotation.Model;

                                 @Model
                                 @SqlRecord
                                 public interface MyRecord {
                                   MyEnum value();
                                 }
                                 """)
        ),
        List.of(new SqlRecordProcessor(), new ModelProcessor(), new ProxyProcessor())
    ).compilesWithoutError()
        .and()
        .generatesSources(javaFile(
            "_MyRecord_SqlRecordBuilder",
            Messages.format(
                """
                package dev.apres.scaffolding.db.generator.test;

                import com.google.common.base.Joiner;
                import com.google.common.collect.ImmutableList;
                import dev.apres.scaffolding.db.sql.SqlRecordReader;
                import dev.apres.scaffolding.type.EnumType;
                import dev.apres.scaffolding.type.StructType;
                import java.lang.String;
                import java.sql.SQLException;
                import java.util.List;
                import javax.annotation.processing.Generated;

                @Generated({
                  "dev.apres.scaffolding.db.generator.test.MyRecord",
                  "dev.apres.scaffolding.db.generator.SqlRecordProcessor"
                })
                public final class _MyRecord_SqlRecordBuilder {

                  private static final List<String> COLUMN_NAMES = ImmutableList.<String>builder()
                    .add("value")
                    .build();

                  private static final StructType STRUCT = new StructType(
                    new StructType.Attribute("value", new EnumType<>(MyEnum.class))
                  );

                  {}

                  public static MyRecord buildByName(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .value(reader.read("value", new EnumType<>(MyEnum.class)))
                      .build();
                  }

                  public static MyRecord buildByIndex(SqlRecordReader reader) throws SQLException {
                    return _MyRecord.builder()
                      .value(reader.read(1, new EnumType<>(MyEnum.class)))
                      .build();
                  }
                }
                """, accessors())
        ));
  }

  @Test
  void testSqlRecordSqlRecordType() throws Exception {
    compile(
        List.of(
            javaFile("MyOtherRecord", """
                                      package dev.apres.scaffolding.db.generator.test;

                                      import dev.apres.scaffolding.db.sql.SqlRecord;
                                      import dev.apres.scaffolding.model.annotation.Model;

                                      @Model
                                      @SqlRecord
                                      public interface MyOtherRecord {
                                        String str();
                                        int num();
                                      }
                                      """),
            javaFile("MyRecord", """
                                 package dev.apres.scaffolding.db.generator.test;

                                 import dev.apres.scaffolding.db.sql.SqlRecord;
                                 import dev.apres.scaffolding.model.annotation.Model;

                                 @Model
                                 @SqlRecord
                                 public interface MyRecord {
                                   String value();
                                   MyOtherRecord other();
                                 }
                                 """)
        ),
        List.of(new SqlRecordProcessor(), new ModelProcessor(), new ProxyProcessor())
    ).compilesWithoutError()
        .and()
        .generatesSources(
            javaFile(
                "_MyOtherRecord_SqlRecordBuilder",
                Messages.format(
                    """
                    package dev.apres.scaffolding.db.generator.test;

                    import com.google.common.base.Joiner;
                    import com.google.common.collect.ImmutableList;
                    import dev.apres.scaffolding.db.sql.SqlRecordReader;
                    import dev.apres.scaffolding.type.NumberType;
                    import dev.apres.scaffolding.type.SimpleType;
                    import dev.apres.scaffolding.type.StructType;
                    import java.lang.String;
                    import java.sql.SQLException;
                    import java.util.List;
                    import javax.annotation.processing.Generated;

                    @Generated({
                      "dev.apres.scaffolding.db.generator.test.MyOtherRecord",
                      "dev.apres.scaffolding.db.generator.SqlRecordProcessor"
                    })
                    public final class _MyOtherRecord_SqlRecordBuilder {

                      private static final List<String> COLUMN_NAMES = ImmutableList.<String>builder()
                        .add("str")
                        .add("num")
                        .build();

                      private static final StructType STRUCT = new StructType(
                        new StructType.Attribute("num", NumberType.INT),
                        new StructType.Attribute("str", SimpleType.STRING)
                      );

                      {}

                      public static MyOtherRecord buildByName(SqlRecordReader reader) throws SQLException {
                        return _MyOtherRecord.builder()
                            .str(reader.read("str", SimpleType.STRING))
                            .num(reader.read("num", NumberType.INT))
                            .build();
                      }

                      public static MyOtherRecord buildByIndex(SqlRecordReader reader) throws SQLException {
                        return _MyOtherRecord.builder()
                            .str(reader.read(1, SimpleType.STRING))
                            .num(reader.read(2, NumberType.INT))
                            .build();
                      }

                    }
                    """, accessors())
            ),
            javaFile(
                "_MyRecord_SqlRecordBuilder",
                Messages.format(
                    """
                    package dev.apres.scaffolding.db.generator.test;

                    import com.google.common.base.Joiner;
                    import com.google.common.collect.ImmutableList;
                    import dev.apres.scaffolding.db.sql.SqlRecordReader;
                    import dev.apres.scaffolding.db.sql.jdbc.StructAsObject;
                    import dev.apres.scaffolding.type.ObjectType;
                    import dev.apres.scaffolding.type.SimpleType;
                    import dev.apres.scaffolding.type.StructType;
                    import java.lang.String;
                    import java.sql.SQLException;
                    import java.util.List;
                    import javax.annotation.processing.Generated;

                    @Generated({
                      "dev.apres.scaffolding.db.generator.test.MyRecord",
                      "dev.apres.scaffolding.db.generator.SqlRecordProcessor"
                    })
                    public final class _MyRecord_SqlRecordBuilder {

                      private static final List<String> COLUMN_NAMES = ImmutableList.<String>builder()
                        .add("value")
                        .add("other")
                        .build();

                      private static final StructType STRUCT = new StructType(
                        new StructType.Attribute("other",
                          new StructAsObject(_MyOtherRecord_SqlRecordBuilder.struct(), new ObjectType(MyOtherRecord.class))),
                        new StructType.Attribute("value", SimpleType.STRING)
                      );

                      {}

                      public static MyRecord buildByName(SqlRecordReader reader) throws SQLException {
                        return _MyRecord.builder()
                            .value(reader.read("value", SimpleType.STRING))
                            .other(reader.read("other",
                              new StructAsObject(_MyOtherRecord_SqlRecordBuilder.struct(), new ObjectType(MyOtherRecord.class))))
                            .build();
                      }

                      public static MyRecord buildByIndex(SqlRecordReader reader) throws SQLException {
                        return _MyRecord.builder()
                            .value(reader.read(1, SimpleType.STRING))
                            .other(reader.read(2, new StructAsObject(_MyOtherRecord_SqlRecordBuilder.struct(), new ObjectType(MyOtherRecord.class))))
                            .build();
                      }

                    }
                    """, accessors())
            )
    );
  }

  @Test
  void testSqlRecordNotModel() throws Exception {
    compile(
        javaFile("MyRecord", """
                             package dev.apres.scaffolding.db.generator.test;

                             import dev.apres.scaffolding.db.sql.SqlRecord;

                             @SqlRecord
                             public interface MyRecord {
                               String value();
                             }
                             """),
        List.of(new SqlRecordProcessor(), new ModelProcessor(), new ProxyProcessor())
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("a SqlRecord must be declared within an interface annotated with @Model: "
                             + "dev.apres.scaffolding.db.generator.test.MyRecord");
  }

  private String accessors() {
    return """
           private static final String SELECT_CLAUSE = '"' + Joiner.on("\\", \\"").join(COLUMN_NAMES) + '"';

             public static List<String> columnNames() {
               return COLUMN_NAMES;
             }

             public static StructType struct() {
               return STRUCT;
             }

             public static String selectClause() {
               return SELECT_CLAUSE;
             }
           """;
  }

  private static Stream<Arguments> types() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(List.of(), "String", List.of("dev.apres.scaffolding.type.SimpleType"), "SimpleType.STRING"))
        .add(Arguments.of(List.of(), "boolean", List.of("dev.apres.scaffolding.type.SimpleType"), "SimpleType.BOOLEAN"))
        .add(Arguments.of(List.of(), "Boolean", List.of("dev.apres.scaffolding.type.SimpleType"), "SimpleType.BOOLEAN"))
        .add(Arguments.of(List.of(), "short", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.SHORT"))
        .add(Arguments.of(List.of(), "Short", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.SHORT"))
        .add(Arguments.of(List.of(), "int", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.INT"))
        .add(Arguments.of(List.of(), "Integer", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.INT"))
        .add(Arguments.of(List.of(), "long", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.LONG"))
        .add(Arguments.of(List.of(), "Long", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.LONG"))
        .add(Arguments.of(List.of("java.math.BigInteger"), "BigInteger", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.BIG_INTEGER"))
        .add(Arguments.of(List.of(), "float", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.FLOAT"))
        .add(Arguments.of(List.of(), "Float", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.FLOAT"))
        .add(Arguments.of(List.of(), "double", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.DOUBLE"))
        .add(Arguments.of(List.of(), "Double", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.DOUBLE"))
        .add(Arguments.of(List.of("java.math.BigDecimal"), "BigDecimal", List.of("dev.apres.scaffolding.type.NumberType"), "NumberType.BIG_DECIMAL"))
        .add(Arguments.of(List.of(), "Number", List.of("dev.apres.scaffolding.type.SimpleType"), "SimpleType.NUMBER"))
        .add(Arguments.of(List.of("java.time.LocalDate"), "LocalDate", List.of("dev.apres.scaffolding.type.DateType"), "DateType.DATE"))
        .add(Arguments.of(List.of("java.time.LocalTime"), "LocalTime", List.of("dev.apres.scaffolding.type.DateType"), "DateType.TIME"))
        .add(Arguments.of(
            List.of("java.time.ZonedDateTime"),
            "ZonedDateTime",
            List.of("dev.apres.scaffolding.type.DateType"),
            "DateType.ZONED_DATE_TIME"
        ))
        .add(Arguments.of(
            List.of("java.time.temporal.TemporalAccessor"),
            "TemporalAccessor",
            List.of("dev.apres.scaffolding.type.SimpleType"),
            "SimpleType.DATE_TIME"
        ))
        .add(Arguments.of(
            List.of("java.util.List"),
            "List<String>",
            List.of("dev.apres.scaffolding.type.ArrayType", "dev.apres.scaffolding.type.SimpleType"),
            "new ArrayType(SimpleType.STRING)"
        ))
        .add(Arguments.of(
            List.of("java.util.Set"),
            "Set<String>",
            List.of("dev.apres.scaffolding.type.ArrayType", "dev.apres.scaffolding.type.SimpleType"),
            "new ArrayType(SimpleType.STRING)"
        ))
        .add(Arguments.of(
            List.of(),
            "Object",
            List.of("dev.apres.scaffolding.type.ObjectType", "java.lang.Object"),
            "new ObjectType(Object.class)"
        ))
        .build();
  }

}
