package dev.apres.scaffolding.rest.generator;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nonnull;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;

import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.OpenApi.Operation;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.DateType;
import dev.apres.scaffolding.type.NumberType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.util.Check;

@SuppressWarnings("PMD.UseConcurrentHashMap")
/* default */ final class JsonSchemaToJava {

  private static final Map<String, JavaType> STRING_FORMATS = Map.of(
      "date-time", new JavaType(ClassName.get(ZonedDateTime.class), CodeBlock.of("$T.ZONED_DATE_TIME", DateType.class)),
      "date", new JavaType(ClassName.get(LocalDate.class), CodeBlock.of("$T.DATE", DateType.class)),
      "time", new JavaType(ClassName.get(LocalTime.class), CodeBlock.of("$T.TIME", DateType.class)),
      "uuid", new JavaType(ClassName.get(UUID.class), CodeBlock.of("$T.UUID", SimpleType.class)),
      "uri", new JavaType(ClassName.get(URI.class), CodeBlock.of("$T.STRING", SimpleType.class))
  );
  private static final Map<String, JavaType> NUMBER_FORMATS = Map.of(
      "integer", new JavaType(ClassName.get(Long.class), CodeBlock.of("$T.LONG", NumberType.class)),
      "decimal", new JavaType(ClassName.get(Double.class), CodeBlock.of("$T.DOUBLE", NumberType.class))
  );
  private static final Map<String, JsonType> JSON_TYPES = Map.of(
      "string", new JsonType(new JavaType(ClassName.get(String.class), CodeBlock.of("$T.STRING", SimpleType.class)), STRING_FORMATS::get),
      "number", new JsonType(new JavaType(ClassName.get(BigDecimal.class), CodeBlock.of("$T.BIG_DECIMAL", NumberType.class)), NUMBER_FORMATS::get),
      "integer", new JsonType(new JavaType(ClassName.get(BigInteger.class), CodeBlock.of("$T.BIG_INTEGER", NumberType.class)), NUMBER_FORMATS::get),
      "boolean", new JsonType(new JavaType(ClassName.get(Boolean.class), CodeBlock.of("$T.BOOLEAN", SimpleType.class)), format -> null)
  );

  /* default */ static final String OBJECT_TYPE = "object";
  /* default */ static final String ARRAY_TYPE = "array";

  private JsonSchemaToJava() {
    throw new AssertionError();
  }

  /* default */ static TypeName convert(
      OperationSchemaProcessor processor,
      ProcessedType<OpenApi> processedType,
      Operation operation,
      String name,
      Schema<?> property
  ) {
    String type = property.getType();
    TypeName javaType;
    if (OBJECT_TYPE.equals(type)) {
      // todo track what has already been generated
      javaType = processor.process(processedType, operation, processor.className(processedType, operation, name), property);
    } else if (ARRAY_TYPE.equals(type)) {
      javaType = ParameterizedTypeName.get(ClassName.get(List.class), convert(processor, processedType, operation, name, property.getItems()));
    } else {
      javaType = convert(operation.value(), property).type();
    }
    return javaType;
  }

  /* default */ static CodeBlock convert(String operation, Parameter parameter) {
    return convert(operation, parameter.getSchema()).valueType();
  }

  private static JavaType convert(String operation, Schema<?> schema) {
    String type = schema.getType();
    if (ARRAY_TYPE.equals(type)) {
      JavaType items = convert(operation, schema.getItems());
      return new JavaType(
          ParameterizedTypeName.get(ClassName.get(List.class), items.type()),
          CodeBlock.of("new $T($L)", ArrayType.class, items.valueType())
      );
    }
    JsonType jsonType = JSON_TYPES.get(type);
    Check.that(jsonType != null)
        .otherwise(() -> SimpleMessage.of("Unknown JSON type '{}' for operation {}", type, operation));
    String format = schema.getFormat();
    JavaType javaType;
    if (format == null) {
      javaType = jsonType.type();
    } else {
      javaType = jsonType.format().apply(format);
      Check.that(javaType != null)
          .otherwise(() -> SimpleMessage.of("Unknown format '{}' of type '{}' for operation {}", format, type, operation));
    }
    return javaType;
  }

  private record JavaType(@Nonnull TypeName type, @Nonnull CodeBlock valueType) {}

  private record JsonType(@Nonnull JavaType type, @Nonnull Function<String, JavaType> format) {}

}
