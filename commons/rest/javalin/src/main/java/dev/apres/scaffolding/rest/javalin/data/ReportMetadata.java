package dev.apres.scaffolding.rest.javalin.data;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.Lists;
import org.immutables.value.Value;

import dev.apres.scaffolding.db.sql.jdbc.StructAsObject;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.rest.RestResponse.Metadata;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.NumberType;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.StructType.Attribute;
import dev.apres.scaffolding.type.ValueType;
import dev.apres.scaffolding.util.Check;

@Model
public interface ReportMetadata extends Metadata {

  @Nonnull
  List<ColumnMetadata> columns();

  @Model
  interface ColumnMetadata {

    @Nonnull
    String name();

    @Nonnull
    String columnType();

    @Nonnull
    JsonType dataType();

    boolean sortable();

  }

  @Model
  interface JsonType {

    @Nonnull
    String type();

    @Nullable
    String format();

    @Nullable
    @Property(name = "enum")
    List<String> enumValues();

    @Nullable
    JsonType items();

    @Nullable
    Map<String, JsonType> properties();

    @Value.Check
    default void validate() {
      if ("array".equals(type())) {
        Check.that(items() != null)
            .otherwise(() -> SimpleMessage.of("Array type must define the items type"));
      }
      if ("object".equals(type())) {
        Check.that(properties() != null && !properties().isEmpty())
            .otherwise(() -> SimpleMessage.of("Object type must define properties"));
      }
    }

    @Property(type = PropertyType.LAZY)
    @Nonnull
    default ValueType valueType() {
      return switch (type()) {
        case "string" -> stringType();
        case "number" -> SimpleType.NUMBER;
        case "integer" -> NumberType.BIG_INTEGER;
        case "boolean" -> SimpleType.BOOLEAN;
        case "array" -> new ArrayType(items().valueType());
        case "object" -> structType();
        default -> throw new InvalidArgumentException(SimpleMessage.of("Unsupported JSON type {}", this));
      };
    }

    private ValueType stringType() {
      String format = format();
      if (format == null) {
        return SimpleType.STRING;
      }
      return switch (format) {
        case "date-time" -> SimpleType.DATE_TIME;
        case "uuid" -> SimpleType.UUID;
        default -> SimpleType.STRING;
      };
    }

    private ValueType structType() {
      List<Attribute> attributes = Lists.newArrayList();
      for (Entry<String, JsonType> property : properties().entrySet()) {
        attributes.add(new Attribute(property.getKey(), property.getValue().valueType()));
      }
      return new StructAsObject(new StructType(attributes), new ObjectType(Object.class));
    }

  }

}
