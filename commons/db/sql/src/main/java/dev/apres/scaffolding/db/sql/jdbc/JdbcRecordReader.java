package dev.apres.scaffolding.db.sql.jdbc;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Struct;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlRecordReader;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.TypeWrapper;
import dev.apres.scaffolding.type.ValueType;
import dev.apres.scaffolding.util.Check;

/**
 * {@link SqlRecordReader} for a JDBC {@link ResultSet}.
 */
public class JdbcRecordReader implements SqlRecordReader {

  private static final Logger LOG = LoggerFactory.getLogger(JdbcRecordReader.class);

  private static final int ARRAY_VALUE_INDEX = 2;

  private final Converter converter;
  private final Map<String, Integer> nameIndex;
  private final ResultSet resultSet;
  private final AtomicInteger metadataReadUntil = new AtomicInteger();
  private List<String> columns;

  protected JdbcRecordReader(Converter converter, ResultSet resultSet) {
    super();
    this.converter = converter;
    this.resultSet = resultSet;
    this.nameIndex = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  }

  @Override
  public <T> T read(@Nonnull String name, @Nonnull ValueType type) throws SQLException {
    return read(index(name), type);
  }

  @Override
  public <T> T read(int index, @Nonnull ValueType type) throws SQLException {
    if (type instanceof ArrayType arrayType) {
      return readArray(index, arrayType);
    }
    if (type instanceof StructType structType) {
      return readStruct(index, structType);
    }
    if (type instanceof StructAsObject structAsObject) {
      return readStructAsObject(index, structAsObject);
    }
    Object value = resultSet.getObject(index);
    if (value instanceof Date date) {
      value = Dates.INSTANCE.fromEpochMs(date.getTime());
    }
    return type.cast(value);
  }

  @Override
  public int columnCount() throws SQLException {
    return resultSet.getMetaData().getColumnCount();
  }

  @Override
  public Iterable<String> columns() throws SQLException {
    int count = resultSet.getMetaData().getColumnCount();
    if (count > metadataReadUntil.get()) {
      ImmutableList.Builder<String> builder = ImmutableList.builder();
      int i;
      for (i = 1; i <= count; i++) {
        String name = resultSet.getMetaData().getColumnName(i);
        builder.add(name);
        nameIndex.put(name, i);
      }
      metadataReadUntil.set(i);
      columns = builder.build();
    } else {
      columns = List.copyOf(nameIndex.keySet());
    }
    return columns;
  }

  protected ResultSet resultSet() {
    return resultSet;
  }

  @SuppressWarnings("unchecked")
  protected  <T> T readArray(int index, @Nonnull ArrayType type) throws SQLException {
    Array array = resultSet.getArray(index);
    if (array == null) {
      return (T) List.of();
    }
    return readArray(array, type);
  }

  protected <T> T readStruct(int index, @Nonnull StructType type) throws SQLException {
    Object value = resultSet.getObject(index);
    if (value == null) {
      return type.cast(Map.of());
    }
    Check.that(value instanceof Struct)
        .otherwise(() -> SimpleMessage.of("Can't read struct out of {}", value), DbException::new);
    return readStruct((Struct) value, type);
  }

  private <T> T readArray(@Nonnull Array array, @Nonnull ArrayType type) throws SQLException {
    List<Object> elements = Lists.newArrayList();
    try (ResultSet arrayResultSet = array.getResultSet()) {
      SqlRecordReader arrayReader = new JdbcRecordReader(converter, arrayResultSet);
      while (arrayResultSet.next()) {
        Object value = arrayReader.read(ARRAY_VALUE_INDEX, type.elementType());
        elements.add(value);
      }
    }
    return type.cast(elements);
  }

  private <T> T readStruct(Struct sqlStruct, @Nonnull StructType type) throws SQLException {
    List<Object> attributes = Lists.newArrayList();
    int idx = 0;
    for (Object attribute : sqlStruct.getAttributes()) {
      if (attribute instanceof Array array) {
        ValueType arrayType = type.attributes().get(idx).type();
        Check.that(arrayType instanceof ArrayType)
            .otherwise(() -> SimpleMessage.of("Can't read SQL array as {}", arrayType));
        attributes.add(readArray(array, (ArrayType) arrayType));
      } else if (attribute instanceof Struct nestedStruct) {
        ValueType nestedType = type.attributes().get(idx).type();
        if (nestedType instanceof StructType structType) {
          attributes.add(readStruct(nestedStruct, structType));
        } else if (nestedType instanceof StructAsObject structAsObject) {
          attributes.add(readStructAsObject(readStruct(nestedStruct, structAsObject.struct()), structAsObject));
        } else {
          throw new UnsupportedBranchException(SimpleMessage.of("Incompatible nested type for a SQL struct: {}", nestedType));
        }
      } else {
        attributes.add(attribute);
      }
      idx++;
    }
    return type.cast(new StructType.Struct(type, attributes));
  }

  private <T> T readStructAsObject(int index, @Nonnull StructAsObject type) throws SQLException {
    StructType.Struct struct = readStruct(index, type.struct());
    return readStructAsObject(struct, type);
  }

  private <T> T readStructAsObject(@Nullable StructType.Struct struct, @Nonnull StructAsObject type) {
    if (struct == null) {
      return null;
    }
    Map<String, Object> map = struct.asMap();
    if (LOG.isTraceEnabled()) {
      LOG.trace("Converting {} to {}", map, type.javaType());
    }
    return converter.convert(map, TypeWrapper.of(type.javaType()));
  }

  private int index(String name) {
    Integer index = nameIndex.get(name);
    if (index == null) {
      synchronized (nameIndex) {
        index = nameIndex.get(name);
        if (index == null) {
          index = columnIndex(name);
        }
      }
    }
    return index;
  }

  private int columnIndex(String name) {
    try {
      ResultSetMetaData metaData = resultSet.getMetaData();
      // read until we find the column we're looking for, put in the cache everything we find until then
      for (int i = metadataReadUntil.incrementAndGet(); i <= metaData.getColumnCount(); i = metadataReadUntil.incrementAndGet()) {
        String columName = metaData.getColumnName(i);
        nameIndex.put(columName, i);
        if (name.equalsIgnoreCase(columName)) {
          return i;
        }
      }
    } catch (SQLException e) {
      throw new DbException(SimpleMessage.of("Error looking for column names '{}'", name), e);
    }
    throw new DbException(SimpleMessage.of("Column name '{}' not found", name));
  }

}
