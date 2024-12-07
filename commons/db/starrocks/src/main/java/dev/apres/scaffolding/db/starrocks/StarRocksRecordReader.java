package dev.apres.scaffolding.db.starrocks;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.jdbc.JdbcRecordReader;
import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.ValueType;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Loop;
import dev.apres.scaffolding.util.Loop.MapOption;

/*
 * The MySQL driver doesn't support arrays or structs, but StarRocks does.
 * We get the data back as a String that looks like JSON, so we try to parse it as-is and hope for the best.
 */
/* default */ class StarRocksRecordReader extends JdbcRecordReader {

  private static final Logger LOG = LoggerFactory.getLogger(StarRocksRecordReader.class);

  private final Serde json;

  /* default */ StarRocksRecordReader(Converter converter, ResultSet resultSet, Serde json) {
    super(converter, resultSet);
    this.json = json;
  }

  @SuppressWarnings("unchecked")
  @Override
  protected <T> T readArray(int index, @Nonnull ArrayType type) throws SQLException {
    return readAsJson(index, type, () -> (T) List.of());
  }

  @Override
  protected <T> T readStruct(int index, @Nonnull StructType type) throws SQLException {
    return readAsJson(index, type, () -> null);
  }

  private <T> T readAsJson(int index, @Nonnull ValueType type, @Nullable Supplier<T> nullValue) throws SQLException {
    Object obj = resultSet().getObject(index);
    if (obj == null) {
      LOG.trace("Null array or struct for column index {}", index);
      return nullValue.get();
    }
    try {
      LOG.trace("Reading array or struct as JSON for column index {}: {}", index, obj);
      Object value = json.deserialize(new StringSerializedInput(String.valueOf(obj)));
      LOG.trace("Read array or struct as JSON for column index {}: {}", index, value);
      if (value instanceof Map<?, ?> map) {
        value = Loop.map(
            map,
            key -> CaseFormats.toCamelCase(String.valueOf(key)),
            Function.identity(),
            EnumFlags.of(MapOption.ALLOW_NULL_VALUES)
        );
      }
      return type.cast(value);
    } catch (SerdeException e) {
      throw new DbException(SimpleMessage.of("Error de-serializing array or struct value as JSON: {}", obj), e);
    }
  }

}
