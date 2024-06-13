package dev.apres.scaffolding.rest.generator;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;
import javax.lang.model.element.Modifier;

import com.google.common.base.CaseFormat;
import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeSpec;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rest.generator.OpenApi.Implementation;
import dev.apres.scaffolding.rest.generator.OpenApi.Operation;
import dev.apres.scaffolding.util.Check;

// generates a Java model from a JSON schema
/* default */
@SuppressWarnings({ "rawtypes", "PMD.ExcessiveImports" })
class OperationSchemaProcessor {

  private static final String SCHEMA_SUFFIX = "_Schema";
  private static final String RESPONSE_PATTERN = "_{}_{}Response" + SCHEMA_SUFFIX;
  private static final String PROPERTY_PATTERN = "_{}_{}_{}" + SCHEMA_SUFFIX;
  private static final String SQL_RECORD = "dev.apres.scaffolding.db.sql.SqlRecord";

  private final ProcessorContext context;

  /* default */ OperationSchemaProcessor(ProcessorContext context) {
    super();
    this.context = context;
  }

  /* default */ ClassName process(ProcessedType<OpenApi> processedType, Operation operation, Schema<?> schema) {
    ClassName name = className(processedType, operation);
    return process(processedType, operation, List.of(), name, schema);
  }

  /* default */ ClassName process(ProcessedType<OpenApi> processedType, Operation operation, List<String> path, ClassName name, Schema<?> schema) {
    // todo: find a way to avoid generating multiple times the same schema under different names
    TypeSpec.Builder generated = TypeSpec.interfaceBuilder(name)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(processedType.name(), operation.value(), ClassName.get(OpenApiProcessor.class)))
        ))
        .addAnnotation(JavaPoet.annotation(Model.class, CodeBlock.of("modelNamePattern = $S", name.simpleName().replace(SCHEMA_SUFFIX, "_Model"))))
        .addAnnotations(modelAnnotations(processedType))
        .addSuperinterface(ParameterizedTypeName.get(ClassName.get(PropertyBasedObject.class), name));

    properties(processedType, operation, path, schema.getProperties(), required(schema)).forEach(generated::addMethod);

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, generated, name, operation.value());

    return name;
  }

  /* default */ ClassName className(ProcessedType<OpenApi> processedType, Operation operation, List<String> path) {
    return className(processedType, operation, (name, model) -> Messages.format(PROPERTY_PATTERN, name, model, Joiner.on("_").join(path)));
  }

  private ClassName className(ProcessedType<OpenApi> processedType, Operation operation) {
    return className(processedType, operation, (name, model) -> Messages.format(RESPONSE_PATTERN, name, model));
  }

  private ClassName className(ProcessedType<OpenApi> processedType, Operation operation, BiFunction<? super String, ? super String, String> pattern) {
    ClassName processedName = ClassName.get(processedType.type());
    String model = CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, operation.value());
    return JavaPoet.generatedClassFrom(processedName, name -> pattern.apply(name, model));
  }

  private Iterable<AnnotationSpec> modelAnnotations(ProcessedType<OpenApi> processedType) {
    Implementation implementation = processedType.annotation().implementation();
    Check.that(implementation == Implementation.JDBC)
        .otherwise(() -> SimpleMessage.of("Unsupported implementation {}", implementation));
    return List.of(AnnotationSpec.builder(ClassName.bestGuess(SQL_RECORD)).build());
  }

  private List<MethodSpec> properties(
      ProcessedType<OpenApi> processedType,
      Operation operation,
      List<String> path,
      Map<String, Schema> properties,
      Collection<String> required
  ) {
    ImmutableList.Builder<MethodSpec> methods = ImmutableList.builder();
    for (Entry<String, Schema> property : properties.entrySet()) {
      methods.add(property(processedType, operation, path, property.getKey(), property.getValue(), required));
    }
    return methods.build();
  }

  private MethodSpec property(
      ProcessedType<OpenApi> processedType,
      Operation operation,
      List<String> path,
      String name,
      Schema<?> schema,
      Collection<String> required
  ) {
    List<String> propertyPath = ImmutableList.<String>builder()
        .addAll(path)
        .add(camelName(name, CaseFormat.UPPER_CAMEL))
        .build();
    MethodSpec.Builder method = MethodSpec.methodBuilder(camelName(name, CaseFormat.LOWER_CAMEL))
        .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
        .addAnnotation(JavaPoet.annotation(Property.class, CodeBlock.of("name = $S", name)))
        .returns(JsonSchemaToJava.convert(this, processedType, operation, propertyPath, schema));
    if (required.contains(name) || JsonSchemaToJava.ARRAY_TYPE.equals(schema.getType())) {
      method.addAnnotation(Nonnull.class);
    } else {
      method.addAnnotation(Nullable.class);
    }
    return method.build();
  }

  private String camelName(String name, CaseFormat caseFormat) {
    if (name.indexOf('_') != -1) {
      return CaseFormat.LOWER_UNDERSCORE.to(caseFormat, name);
    }
    return CaseFormat.LOWER_CAMEL.to(caseFormat, name);
  }

  private List<String> required(Schema<?> schema) {
    List<String> required = schema.getRequired();
    return required == null ? List.of() : required;
  }

}
