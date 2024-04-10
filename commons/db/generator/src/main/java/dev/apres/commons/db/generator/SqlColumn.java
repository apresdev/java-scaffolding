package dev.apres.scaffolding.db.generator;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

import com.google.common.base.CaseFormat;
import com.google.common.collect.ImmutableMap;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.TypeName;

import dev.apres.scaffolding.db.sql.SqlRecord;
import dev.apres.scaffolding.db.sql.jdbc.StructAsObject;
import dev.apres.scaffolding.generator.annotproc.ParameterizedTypes;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.model.generator.ProcessedModelProperty;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.DateType;
import dev.apres.scaffolding.type.EnumType;
import dev.apres.scaffolding.type.NumberType;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.type.SimpleType;

@SuppressWarnings({ "PMD.CouplingBetweenObjects", "PMD.ExcessiveImports" })
/* default */ class SqlColumn {

  private static final String ENUM_TEMPLATE = "$T.$L";

  private static final Map<Class<?>, CodeBlock> TYPE_MAPPING = ImmutableMap.<Class<?>, CodeBlock>builder()
      .put(String.class, CodeBlock.of(ENUM_TEMPLATE, SimpleType.class, "STRING"))
      .put(Boolean.class, CodeBlock.of(ENUM_TEMPLATE, SimpleType.class, "BOOLEAN"))

      // numbers
      .put(Short.class, CodeBlock.of(ENUM_TEMPLATE, NumberType.class, "SHORT"))
      .put(Integer.class, CodeBlock.of(ENUM_TEMPLATE, NumberType.class, "INT"))
      .put(Long.class, CodeBlock.of(ENUM_TEMPLATE, NumberType.class, "LONG"))
      .put(BigInteger.class, CodeBlock.of(ENUM_TEMPLATE, NumberType.class, "BIG_INTEGER"))
      .put(Float.class, CodeBlock.of(ENUM_TEMPLATE, NumberType.class, "FLOAT"))
      .put(Double.class, CodeBlock.of(ENUM_TEMPLATE, NumberType.class, "DOUBLE"))
      .put(BigDecimal.class, CodeBlock.of(ENUM_TEMPLATE, NumberType.class, "BIG_DECIMAL"))
      .put(Number.class, CodeBlock.of(ENUM_TEMPLATE, SimpleType.class, "NUMBER"))

      // dates
      .put(LocalDate.class, CodeBlock.of(ENUM_TEMPLATE, DateType.class, "DATE"))
      .put(LocalTime.class, CodeBlock.of(ENUM_TEMPLATE, DateType.class, "TIME"))
      .put(ZonedDateTime.class, CodeBlock.of(ENUM_TEMPLATE, DateType.class, "ZONED_DATE_TIME"))
      .put(TemporalAccessor.class, CodeBlock.of(ENUM_TEMPLATE, SimpleType.class, "DATE_TIME"))

      // uuid
      .put(UUID.class, CodeBlock.of(ENUM_TEMPLATE, SimpleType.class, "UUID"))
      .build();

  private final ProcessedModelProperty property;
  private final CodeBlock readAs;
  private final String camelName;
  private final String snakeName;

  /* default */ SqlColumn(ProcessorContext context, ProcessedModelProperty property, Map<String, TypeMirror> variableTypes) {
    super();
    this.property = property;
    this.camelName = property.method().getSimpleName().toString();
    this.snakeName = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, property.name());
    ParameterizedTypes parameterizedTypes = new ParameterizedTypes(context, variableTypes);
    TypeMirror returnType = parameterizedTypes.resolve(property.method().getReturnType());
    this.readAs = readAs(context, returnType);
  }

  /* default */ String name() {
    return property.name();
  }

  /* default */ String sqlName() {
    return snakeName;
  }

  // the type of the column as a ValueType
  /* default */ CodeBlock readAs() {
    return readAs;
  }

  /* default */ CodeBlock readByName() {
    return CodeBlock.of("\n.$L(reader.read($S, $L))", camelName, sqlName(), readAs);
  }

  /* default */ CodeBlock readByIndex(int index) {
    return CodeBlock.of("\n.$L(reader.read($L, $L))", camelName, index, readAs);
  }

  // converts the type of the column to a ValueType that can be passed to the SqlRecordReader
  private static CodeBlock readAs(ProcessorContext context, TypeMirror type) {
    Types types = context.types();

    // first check simple types for which there is an explicit mapping
    for (Entry<Class<?>, CodeBlock> entry : TYPE_MAPPING.entrySet()) {
      if (types.isAssignable(type, context.getType(entry.getKey()))) {
        return entry.getValue();
      }
    }
    // enum types
    if (types.isAssignable(type, context.getType(Enum.class))) {
      return CodeBlock.of("new $T<>($T.class)", EnumType.class, TypeName.get(type));
    }
    // array types
    if (context.isIterableType(type) && type instanceof DeclaredType declaredType) {
      return CodeBlock.of("new $T($L)", ArrayType.class, readAs(context, declaredType.getTypeArguments().get(0)));
    }

    // otherwise assume it's a complex object
    CodeBlock objectType = CodeBlock.of("new $T($T.class)", ObjectType.class, type);
    Element typeElement = context.types().asElement(type);

    if (typeElement.getAnnotation(SqlRecord.class) == null) {
      return objectType;
    }

    // if the type is annotated with SqlRecord, then we can extract its SQL structure from the generated record builder
    ClassName typeRecordBuilder = RecordBuilderProcessor.sqlRecordBuilderClassName((TypeElement) context.types().asElement(type));
    CodeBlock struct = CodeBlock.of("$T.struct()", typeRecordBuilder);
    return CodeBlock.of("new $T($L, $L)", StructAsObject.class, struct, objectType);
  }

}
