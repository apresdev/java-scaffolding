package dev.apres.scaffolding.rest.javalin.data;

import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.db.sql.jdbc.StructAsObject;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.rest.javalin.data.ReportMetadata.JsonType;
import dev.apres.scaffolding.serde.jackson.yaml.TestYamlSerializable;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.NumberType;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.StructType.Attribute;
import dev.apres.scaffolding.type.ValueType;

class ReportMetadataTest extends BaseTest implements TestYamlSerializable<ReportMetadata>, TestGeneratedModelObject<ReportMetadata> {

  @Override
  public InstanceWrapper<ReportMetadata> instances() {
    return new InstanceWrapper<>(
        () -> _ReportMetadata.builder()
            .addColumn(_ColumnMetadata.builder()
                           .name("col1")
                           .columnType("dimension")
                           .dataType(_JsonType.builder().type("string").build())
                           .sortable(true)
                           .build())
            .addColumn(_ColumnMetadata.builder()
                           .name("col2")
                           .columnType("measure")
                           .dataType(_JsonType.builder().type("number").build())
                           .sortable(true)
                           .build())
            .total(2)
            .build(),
        _ReportMetadata.builder()
            .addColumn(_ColumnMetadata.builder()
                           .name("col1")
                           .columnType("dimension")
                           .dataType(_JsonType.builder().type("string").format("uuid").build())
                           .sortable(true)
                           .build())
            .addColumn(_ColumnMetadata.builder()
                           .name("col2")
                           .columnType("measure")
                           .dataType(_JsonType.builder().type("number").build())
                           .sortable(true)
                           .build())
            .addColumn(_ColumnMetadata.builder()
                           .name("col3")
                           .columnType("measure")
                           .dataType(_JsonType.builder().type("integer").build())
                           .sortable(false)
                           .build())
            .total(3)
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           total: 2
           columns:
             - name: col1
               columnType: dimension
               dataType:
                 type: string
               sortable: true
             - name: col2
               columnType: measure
               dataType:
                 type: number
               sortable: true
           """;
  }

  @ParameterizedTest
  @MethodSource("jsonToJavaType")
  void testJsonToJavaType(JsonType jsonType, ValueType javaType) throws Exception {
    Truth.assertThat(jsonType.valueType()).isEqualTo(javaType);
  }

  @Test
  void testUnsupportedJsonType() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> _JsonType.builder().type("bad").build().valueType());
  }

  @Test
  void testArrayWithoutItems() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> _JsonType.builder().type("array").build());
  }

  @Test
  void testObjectWithoutProperties() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> _JsonType.builder().type("object").build());
  }

  private static Stream<Arguments> jsonToJavaType() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(_JsonType.builder().type("string").build(), SimpleType.STRING))
        .add(Arguments.of(_JsonType.builder().type("string").format("date-time").build(), SimpleType.DATE_TIME))
        .add(Arguments.of(_JsonType.builder().type("string").format("uuid").build(), SimpleType.UUID))
        .add(Arguments.of(_JsonType.builder().type("string").format("other").build(), SimpleType.STRING))
        .add(Arguments.of(_JsonType.builder().type("number").build(), SimpleType.NUMBER))
        .add(Arguments.of(_JsonType.builder().type("integer").build(), NumberType.BIG_INTEGER))
        .add(Arguments.of(_JsonType.builder().type("boolean").build(), SimpleType.BOOLEAN))
        .add(Arguments.of(
            _JsonType.builder().type("array").items(_JsonType.builder().type("string").build()).build(),
            new ArrayType(SimpleType.STRING)
        ))
        .add(Arguments.of(
            _JsonType.builder()
                .type("object")
                .putProperty("k1", _JsonType.builder().type("string").build())
                .putProperty("k2", _JsonType.builder().type("number").build())
                .build(),
            new StructAsObject(
                new StructType(new Attribute("k1", SimpleType.STRING), new Attribute("k2", SimpleType.NUMBER)),
                new ObjectType(Object.class)
            )
        ))
        .build();
  }

}
