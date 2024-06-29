package dev.apres.scaffolding.rest.javalin.data;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import io.github.classgraph.Resource;

import dev.apres.scaffolding.db.sql.SqlRecordReader;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.javalin.data.ReportMetadata.ColumnMetadata;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.type.TypeWrapper;
import dev.apres.scaffolding.type.ValueType;
import dev.apres.scaffolding.util.Classes;
import dev.apres.scaffolding.util.Resources;

/* default */ final class Reports {

  private static final String ENDPOINT_SUFFIX = "Endpoint";
  private static final String METADATA_SUFFIX = "_reports_metadata.yaml";

  private Reports() {
    throw new AssertionError();
  }

  /* default */ static Map<String, List<ColumnMetadata>> reportsMetadata(Class<?> endpoint, Serde serde) {
    String metadataFile = Classes.simpleName(endpoint).replace(ENDPOINT_SUFFIX, METADATA_SUFFIX).replace("__", "_");
    String resourcePath = Messages.format("{}/{}", endpoint.getPackageName().replace('.', '/'), metadataFile);
    try (
        Resource resource = Resources.find(resourcePath)
            .orElseThrow(() -> new InvalidArgumentException(SimpleMessage.of("Missing report metadata {}", resourcePath)))
    ) {
      return serde.deserialize(
          new StreamSerializedInput(IoSuppliers.from(resource)),
          TypeWrapper.builder(Map.class)
              .addParameter(String.class)
              .addParameter(TypeWrapper.of(List.class, ColumnMetadata.class))
              .build()
      );
    }
  }

  /* default */ static Collection<?> sqlRecordBuilder(SqlRecordReader reader, Iterable<? extends ColumnMetadata> columns) throws SQLException {
    List<Object> values = Lists.newArrayList();
    int pos = 1;
    for (ColumnMetadata column : columns) {
      ValueType type = column.dataType().valueType();
      values.add(reader.read(pos++, type));
    }
    return Collections.unmodifiableCollection(values);
  }

}
