package dev.apres.scaffolding.db.sql.jdbc;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Struct;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.NumberType;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.StructType.Attribute;
import dev.apres.scaffolding.type.TypeWrapper;

class JdbcRecordReaderTest extends BaseTest {

  @Mock
  private ResultSet resultSet;
  @Mock
  private ResultSetMetaData resultSetMetaData;
  @Mock
  private Array sqlArray;
  @Mock
  private Struct sqlStruct;
  @Mock
  private Converter converter;

  private JdbcRecordReader reader;

  @BeforeEach
  void beforeEach() throws Exception {
    reader = new JdbcRecordReader(converter, resultSet);
    when(resultSet.getMetaData()).thenReturn(resultSetMetaData);
  }

  @Test
  void testMetadataException() throws Exception {
    when(resultSetMetaData.getColumnCount()).thenReturn(2);
    when(resultSetMetaData.getColumnName(1)).thenThrow(new SQLException("error"));
    Assertions.assertThrows(DbException.class, () -> reader.read("col", SimpleType.STRING));
  }

  @Test
  void testReadArray() throws Exception {
    when(resultSet.getArray(1)).thenReturn(sqlArray);
    when(sqlArray.getResultSet()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true, true, true, false);
    when(resultSet.getObject(2)).thenReturn("a", "b", "c");
    Collection<String> values = reader.read(1, new ArrayType(SimpleType.STRING));
    Truth.assertThat(values).containsExactly("a", "b", "c");
  }

  @Test
  void testReadArrayWithNullValue() throws Exception {
    when(resultSet.getArray(1)).thenReturn(sqlArray);
    when(sqlArray.getResultSet()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true, true, true, false);
    when(resultSet.getObject(2)).thenReturn("a", null, "c");
    Collection<String> values = reader.read(1, new ArrayType(SimpleType.STRING));
    Truth.assertThat(values).containsExactly("a", null, "c");
  }

  @Test
  void testReadNullArray() throws Exception {
    when(resultSet.getArray(1)).thenReturn(null);
    Collection<String> values = reader.read(1, new ArrayType(SimpleType.STRING));
    Truth.assertThat(values).isEmpty();
  }

  @Test
  void testReadStruct() throws Exception {
    when(resultSet.getObject(1)).thenReturn(sqlStruct);
    when(sqlStruct.getAttributes()).thenReturn(new Object[] { "a", 1 });
    StructType type = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    StructType.Struct struct = reader.read(1, type);
    Truth.assertThat(struct).isEqualTo(new StructType.Struct(type, List.of("a", 1)));
  }

  @Test
  void testReadNullStruct() throws Exception {
    when(resultSet.getObject(1)).thenReturn(null);
    StructType type = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    StructType.Struct struct = reader.read(1, type);
    Truth.assertThat(struct).isEqualTo(type.cast(Map.of()));
  }

  @Test
  void testReadStructAsObject() throws Exception {
    when(resultSet.getObject(1)).thenReturn(sqlStruct);
    when(sqlStruct.getAttributes()).thenReturn(new Object[] { "a", 1 });
    when(converter.convert(Map.of("a", "a", "b", 1), TypeWrapper.of(MyPojo.class))).thenReturn(new MyPojo("a", 1));
    StructType structType = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    ObjectType objectType = new ObjectType(MyPojo.class);
    MyPojo pojo = reader.read(1, new StructAsObject(structType, objectType));
    Truth.assertThat(pojo).isEqualTo(new MyPojo("a", 1));
  }

  @Test
  void testReadNullStructAsObject() throws Exception {
    when(resultSet.getObject(1)).thenReturn(null);
    StructType structType = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    ObjectType objectType = new ObjectType(MyPojo.class);
    MyPojo pojo = reader.read(1, new StructAsObject(structType, objectType));
    Truth.assertThat(pojo).isNull();
  }

  @Test
  void testReadArrayOfStructAsObject() throws Exception {
    when(resultSet.getArray(1)).thenReturn(sqlArray);
    when(sqlArray.getResultSet()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getObject(2)).thenReturn(sqlStruct);

    when(sqlStruct.getAttributes()).thenReturn(new Object[] { "a", 1 }, new Object[] { "b", 2 });
    when(converter.convert(Map.of("a", "a", "b", 1), TypeWrapper.of(MyPojo.class))).thenReturn(new MyPojo("a", 1));
    when(converter.convert(Map.of("a", "b", "b", 2), TypeWrapper.of(MyPojo.class))).thenReturn(new MyPojo("b", 2));

    StructType structType = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    ObjectType objectType = new ObjectType(MyPojo.class);
    Collection<MyPojo> values = reader.read(1, new ArrayType(new StructAsObject(structType, objectType)));
    Truth.assertThat(values).containsExactly(new MyPojo("a", 1), new MyPojo("b", 2));
  }

  @Test
  void testReadStructWithArrayAsObject() throws Exception {
    when(resultSet.getObject(1)).thenReturn(sqlStruct);
    when(sqlStruct.getAttributes()).thenReturn(new Object[] { "a", sqlArray });

    when(sqlArray.getResultSet()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true, true, true, false);
    when(resultSet.getObject(2)).thenReturn(1, 2, 3);

    when(converter.convert(argThat(map -> {
      Truth.assertThat(((Map<?, ?>) map).get("str")).isEqualTo("a");
      Truth.assertThat((Collection<?>) ((Map<?, ?>) map).get("nums")).containsExactly(1, 2, 3);
      return true;
    }), eq(TypeWrapper.of(MyPojoWithArray.class))))
        .thenReturn(new MyPojoWithArray("a", List.of(1, 2, 3)));
    StructType structType = new StructType(new Attribute("str", SimpleType.STRING), new Attribute("nums", new ArrayType(NumberType.INT)));
    ObjectType objectType = new ObjectType(MyPojoWithArray.class);
    MyPojoWithArray pojo = reader.read(1, new StructAsObject(structType, objectType));
    Truth.assertThat(pojo).isEqualTo(new MyPojoWithArray("a", List.of(1, 2, 3)));
  }

  @Test
  void testReadStructWithNestedStruct() throws Exception {
    when(resultSet.getObject(1)).thenReturn(sqlStruct);
    when(sqlStruct.getAttributes()).thenReturn(
        new Object[] { sqlStruct },
        new Object[] { "a", 1 }
    );
    StructType nestedStruct = new StructType(new Attribute("a", SimpleType.STRING), new Attribute("b", NumberType.INT));
    StructType structType = new StructType(new Attribute("pojo", nestedStruct));
    StructType.Struct struct = reader.read(1, structType);
    Truth.assertThat(struct).isEqualTo(new StructType.Struct(structType, List.of(new StructType.Struct(nestedStruct, List.of("a", 1)))));
  }

  @Test
  void testReadStructAsObjectWithNestedStructAsObject() throws Exception {
    when(resultSet.getObject(1)).thenReturn(sqlStruct);
    when(sqlStruct.getAttributes()).thenReturn(
        new Object[] { sqlStruct },
        new Object[] { "a", 1 }
    );
    when(converter.convert(Map.of("a", "a", "b", 1), TypeWrapper.of(MyPojo.class))).thenReturn(new MyPojo("a", 1));
    when(converter.convert(Map.of("pojo", new MyPojo("a", 1)), TypeWrapper.of(MyNestedPojo.class)))
        .thenReturn(new MyNestedPojo(new MyPojo("a", 1)));
    StructType structType = new StructType(
        new Attribute("pojo", new StructAsObject(new StructType(
            new Attribute("a", SimpleType.STRING),
            new Attribute("b", NumberType.INT)
        ), new ObjectType(MyPojo.class)))
    );
    ObjectType objectType = new ObjectType(MyNestedPojo.class);
    MyNestedPojo pojo = reader.read(1, new StructAsObject(structType, objectType));
    Truth.assertThat(pojo).isEqualTo(new MyNestedPojo(new MyPojo("a", 1)));
  }

  @Test
  void testReadStructWithInvalidNestedStruct() throws Exception {
    when(resultSet.getObject(1)).thenReturn(sqlStruct);
    when(sqlStruct.getAttributes()).thenReturn(new Object[] { sqlStruct });
    StructType structType = new StructType(new Attribute("a", SimpleType.STRING));
    Assertions.assertThrows(UnsupportedBranchException.class, () -> reader.read(1, structType));
  }

  @Test
  void testColumnCount() throws Exception {
    when(resultSetMetaData.getColumnCount()).thenReturn(3);
    Truth.assertThat(reader.columnCount()).isEqualTo(3);
  }

  @Test
  void testColumns() throws Exception {
    mockColumnNames();
    Truth.assertThat(reader.columns()).containsExactly("col2", "col1", "col3");
    Truth.assertThat(getField(reader, Map.class)).containsExactly("col1", 2, "col2", 1, "col3", 3);
  }

  @Test
  void testColumnsAlreadyRead() throws Exception {
    mockColumnNames();
    when(resultSet.getObject(anyInt())).thenReturn("val");
    reader.read("col1", SimpleType.STRING);
    reader.read("col2", SimpleType.STRING);
    reader.read("col3", SimpleType.STRING);
    Truth.assertThat(reader.columns()).containsExactly("col2", "col1", "col3");
    verify(resultSetMetaData, times(1)).getColumnName(1);
    verify(resultSetMetaData, times(1)).getColumnName(2);
    verify(resultSetMetaData, times(1)).getColumnName(3);
  }

  private void mockColumnNames() throws Exception {
    when(resultSetMetaData.getColumnCount()).thenReturn(3);
    when(resultSetMetaData.getColumnName(1)).thenReturn("col2");
    when(resultSetMetaData.getColumnName(2)).thenReturn("col1");
    when(resultSetMetaData.getColumnName(3)).thenReturn("col3");
  }

  private record MyPojo(String a, int b) {}

  private record MyPojoWithArray(String str, List<Integer> nums) {}

  private record MyNestedPojo(MyPojo pojo) {}

}
