package dev.apres.scaffolding.db.generator;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import javax.annotation.processing.Generated;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.FieldSpec;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;

import dev.apres.scaffolding.db.sql.SqlRecordReader;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.annotproc.RecursiveInterfaceVisitor;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.model.generator.BaseModelVisitor;
import dev.apres.scaffolding.model.generator.ProcessedModelProperty;
import dev.apres.scaffolding.type.StructType;
import dev.apres.scaffolding.type.StructType.Attribute;

@SuppressWarnings("PMD.ExcessiveImports")
/* default */ class RecordBuilderProcessor {

  private static final String NAME_PATTERN = "_{}_SqlRecordBuilder";
  private static final String COLUMN_NAMES = "COLUMN_NAMES";
  private static final String STRUCT = "STRUCT";
  private static final String SELECT_CLAUSE = "SELECT_CLAUSE";

  private final ProcessorContext context;

  /* default */ RecordBuilderProcessor(ProcessorContext context) {
    super();
    this.context = context;
  }

  /* default */ void process(ProcessedType<?> processedType) {
    ClassName name = sqlRecordBuilderClassName(processedType.type());
    TypeSpec.Builder generated = TypeSpec.classBuilder(name)
        .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(processedType.name(), ClassName.get(SqlRecordProcessor.class)))
        ));

    // visit the type to find all properties mapping to a SQL column
    List<SqlColumn> columns = Lists.newArrayList();
    RecursiveInterfaceVisitor.visit(
        context,
        processedType.type(),
        new RecordVisitor(),
        (property, variableTypes) -> columns.add(new SqlColumn(context, property, variableTypes))
    );

    generated
        .addField(columnNames(columns))
        .addField(struct(columns))
        .addField(select())
        .addMethod(fieldAccessor("columnNames", ParameterizedTypeName.get(List.class, String.class), COLUMN_NAMES))
        .addMethod(fieldAccessor("struct", ClassName.get(StructType.class), STRUCT))
        .addMethod(fieldAccessor("selectClause", ClassName.get(String.class), SELECT_CLAUSE))
        .addMethod(buildByName(processedType, columns))
        .addMethod(buildByIndex(processedType, columns));

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, generated, name, processedType);
  }

  // creates a list of the column names available in the object
  // private static final List<String> COLUMN_NAMES = ImmutableList.<String>builder()
  //   .add(col1)
  //   ...
  //   .build();
  private FieldSpec columnNames(Iterable<? extends SqlColumn> columns) {
    CodeBlock.Builder builder = CodeBlock.builder()
        .add("$T.<$T>builder()", ImmutableList.class, String.class);
    for (SqlColumn column : columns) {
      builder.add("\n.add($S)", column.sqlName());
    }
    return FieldSpec.builder(ParameterizedTypeName.get(List.class, String.class), COLUMN_NAMES)
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
        .initializer(builder.add("\n.build()").build())
        .build();
  }

  // creates a Struct from the columns in the object
  // private static final StructType STRUCT = new StructType(
  //   new StructType.Attribute("col1", SimpleType.STRING),
  //   ...
  // );
  private FieldSpec struct(Collection<? extends SqlColumn> columns) {
    CodeBlock.Builder builder = CodeBlock.builder()
        .add("new $T(", StructType.class);
    AtomicBoolean notFirst = new AtomicBoolean(false);
    columns.stream()
        .sorted(Comparator.comparing(SqlColumn::name))
        .forEach(column -> {
          if (notFirst.getAndSet(true)) {
            builder.add(",");
          }
          builder.add("\n  new $T($S, $L)", Attribute.class, column.name(), column.readAs());
        });
    return FieldSpec.builder(ClassName.get(StructType.class), STRUCT)
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
        .initializer(builder.add("\n)").build())
        .build();
  }

  // creates the clause to use to select all columns from the object
  // private static final String SELECT_CLAUSE = '"' + Joiner.on(\"", \").join(COLUMN_NAMES) + '"';
  private FieldSpec select() {
    return FieldSpec.builder(String.class, SELECT_CLAUSE)
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
        .initializer("'\"' + $T.on(\"\\\", \\\"\").join($L) + '\"'", Joiner.class, COLUMN_NAMES)
        .build();
  }

  // creates an accessor for a given field
  private MethodSpec fieldAccessor(String name, TypeName type, String field) {
    return MethodSpec.methodBuilder(name)
        .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
        .returns(type)
        .addStatement("return $L", field)
        .build();
  }

  // builds an instance of the object using a SqlRecordReader and the column names
  private MethodSpec buildByName(ProcessedType<?> processedType, List<? extends SqlColumn> columns) {
    return buildRecord("buildByName", processedType, columns, (column, index) -> column.readByName());
  }

  // builds an instance of the object using a SqlRecordReader and the column positions
  private MethodSpec buildByIndex(ProcessedType<?> processedType, List<? extends SqlColumn> columns) {
    return buildRecord("buildByIndex", processedType, columns, (column, index) -> column.readByIndex(index + 1));
  }

  // builds an instance of the object using a SqlRecordReader
  // public static MyRecord buildByName(SqlRecordReader reader) throws SQLException {
  //   return _MyRecord.builder()
  //     .col1(reader.read("col1", SimpleType.STRING))
  //     ...
  //     .build();
  // }
  private MethodSpec buildRecord(
      String name,
      ProcessedType<?> processedType,
      List<? extends SqlColumn> columns,
      BiFunction<? super SqlColumn, ? super Integer, CodeBlock> readColumn
  ) {
    CodeBlock.Builder builder = CodeBlock.builder()
        .add("_$L.builder()", JavaPoet.baseClassName(processedType.name().simpleName()));
    for (int i = 0; i < columns.size(); i++) {
      builder.add(readColumn.apply(columns.get(i), i));
    }
    return MethodSpec.methodBuilder(name)
        .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
        .addParameter(TypeName.get(SqlRecordReader.class), "reader")
        .addException(SQLException.class)
        .returns(processedType.name())
        .addStatement("return $L\n.build()", builder.build())
        .build();
  }

  /* default */ static ClassName sqlRecordBuilderClassName(TypeElement type) {
    return JavaPoet.generatedClassFrom(ClassName.get(type), NAME_PATTERN);
  }

  private static class RecordVisitor extends BaseModelVisitor<ProcessedModelProperty, ProcessorContext> {

    @Override
    public Optional<ProcessedModelProperty> visitExecutable(ExecutableElement e, ProcessorContext context) {
      if (isPublicNoArg(e) && !isIgnored(e) && isModelProperty(e)) {
        return Optional.of(new ProcessedModelProperty(e));
      }
      return Optional.empty();
    }

  }

}
