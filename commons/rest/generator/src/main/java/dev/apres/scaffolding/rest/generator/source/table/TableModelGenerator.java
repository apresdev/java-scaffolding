package dev.apres.scaffolding.rest.generator.source.table;

import static dev.apres.scaffolding.rest.generator.JsonSchemaToJava.JSON_TYPES;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.processing.Generated;
import javax.inject.Inject;
import javax.lang.model.element.Modifier;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.FieldSpec;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.WildcardTypeName;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Entity;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.OwnershipType;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;
import dev.apres.scaffolding.model.annotation.Model.Secret;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rest.generator.ApresOpenApiExtensions;
import dev.apres.scaffolding.rest.generator.JsonSchemaToJava.JavaType;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.OpenApi.Implementation;
import dev.apres.scaffolding.rest.generator.OpenApi.Operation;
import dev.apres.scaffolding.rest.generator.OpenApi.Source;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.Unresolved;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;
import dev.apres.scaffolding.rest.generator.util.CompilerMessages;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;
import dev.apres.scaffolding.util.English;
import dev.apres.scaffolding.util.Loop;

/**
 * The {@link TableModelGenerator} is used to create model interfaces for all entities that are managed by a {@link Implementation#TABLE}
 * {@link Source}.
 */
@SuppressWarnings({ "PMD.ExcessiveImports", "PMD.CouplingBetweenObjects" })
    /* */ class TableModelGenerator implements ModelGenerator {

  /**
   * The collection of interfaces that should be applied to entities.
   */
  private static final List<OptionalSuperInterface> ENTITY_INTERFACES = List.of(
      new OptionalSuperInterface(Createable.class, ApresOpenApiExtensions::createable),
      new OptionalSuperInterface(Updateable.class, ApresOpenApiExtensions::updateable),
      new OptionalSuperInterface(Deleteable.class, ApresOpenApiExtensions::deleteable)
  );
  private static final String OBJECT = "object";
  private static final String ARRAY = "array";

  @Nonnull
  private final OpenApiProvider openApiProvider;

  @Inject
    /* default */ TableModelGenerator(
      @Unresolved @Nonnull final OpenApiProvider openApiProvider
  ) {
    this.openApiProvider = openApiProvider;
  }

  /**
   * Generates strongly typed model interfaces for all entities used in {@link Implementation#TABLE} sources.
   *
   * @param annotation The OpenAPI annotations.
   */
  @Override
  public void generateModels(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final OpenApi annotation
  ) {
    Check.notNull(context, "context");
    Check.notNull(annotation, "annotation");

    // First, find all model names that are used in table sources
    final var modelNames = Arrays.stream(annotation.sources())
        .filter(source -> source.implementation() == Implementation.TABLE)
        .flatMap(source -> Arrays.stream(source.operations()))
        .map(Operation::entity)
        .filter(s -> !s.isEmpty())
        .collect(Collectors.toSet());

    for (final var modelName : modelNames) {
      final var path = List.<String>of();

      generateSchemaComponent(
          context.processorContext(), modelName, annotation, context.packageName(), ENTITY_INTERFACES, getSchema(modelName, path), true);

      if (openApiProvider.get().getComponents().getSchemas().containsKey(modelName + "Input")) {
        generateSchemaComponent(
            context.processorContext(), modelName + "Input", annotation, context.packageName(), List.of(), getSchema(modelName + "Input", path),
            false
        );
      }
    }

    // Create a helper class that enumerates all known entities.
    generateModelIndex(context, modelNames);
  }

  private void generateModelIndex(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final Set<String> modelNames
  ) {
    // TODO: Move where the Index class is placed.  This could, in theory, collide with a model named "Index"
    final var modelsPackage = context.packageName() + ".models";
    final var className = ClassName.get(context.packageName(), "_Entities");

    final var generated = TypeSpec.classBuilder(className)
        .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
        .addJavadoc(
            """
            A utility class used to index all known entity models.
            """
        )
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(ClassName.get(TableModelGenerator.class)))
        ))
        .addField(
            FieldSpec.builder(
                    ParameterizedTypeName.get(
                        ClassName.get(Set.class),
                        ParameterizedTypeName.get(
                            ClassName.get(Class.class),
                            WildcardTypeName.subtypeOf(Object.class)
                        )
                    ),
                    "ENTITIES",
                    Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL
                )
                .addJavadoc(
                    """
                    The enumerated set of all known entity models.
                    """
                )
                .initializer(
                    """
                    $T.of(
                        $L
                    );
                    """,
                    ClassName.get(Set.class),
                    modelNames.stream()
                        .map(
                            name -> CodeBlock
                                .of(
                                    "$T.class",
                                    ClassName.get(modelsPackage, name)
                                )
                        )
                        .collect(
                            CodeBlock.joining(",\n    ")
                        )
                )
                .build()
        )
        .addMethod(
            MethodSpec.constructorBuilder()
                .addModifiers(Modifier.PRIVATE)
                .addJavadoc(
                    """
                    Hide the constructor of this utility class.
                    """
                )
                .addCode(
                    """
                    throw new $T();
                    """,
                    ClassName.get(AssertionError.class)
                )
                .build()
        )
        .addMethod(
            MethodSpec.methodBuilder("entities")
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                .addJavadoc(
                    """
                    Provides the enumerated set of all known entity models.
                    """
                )
                .returns(
                    ParameterizedTypeName.get(
                        ClassName.get(Set.class),
                        ParameterizedTypeName.get(
                            ClassName.get(Class.class),
                            WildcardTypeName.subtypeOf(Object.class)
                        )
                    )
                )
                .addCode("return ENTITIES;")
                .build()
        );

    JavaPoet.writeGenerated(
        context.processorContext().filer(), context.processorContext()::info, context.processorContext()::error,
        generated, className, "Index"
    );

  }

  private <T> TypeName generate(
      @Nonnull final ProcessorContext context,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final List<String> path,
      @Nonnull final Schema<T> schema
  ) {

    Check.notNull(schema, "schema");

    // Short circuit handling of ref.
    final var ref = schema.get$ref();
    if (null != ref) {
      // TODO: This only handles internal refs...
      return generateRef(
          context, annotation, packageName, resolve(path, "$ref"), ref, Iterables.getLast(Splitter.on('/').split(ref)));
    }

    final var type = schema.getType();
    if (OBJECT.equalsIgnoreCase(type)) {
      return generateInnerSchema(context, annotation, packageName, path, schema);
    }

    if (ARRAY.equalsIgnoreCase(type)) {
      return generateArray(context, annotation, packageName, path, schema);
    }

    return generateScalar(schema);
  }

  @Nonnull
  private Schema getSchema(@Nonnull final String modelName, @Nonnull final List<String> path) {
    // Get the referenced schema.
    final Schema<?> schema = openApiProvider.get().getComponents().getSchemas().get(modelName);
    Check.that(null != schema)
        .otherwise(
            () -> SimpleMessage.of(
                "could not find schema for entity: {}, path: {}",
                modelName,
                Joiner.on('.').join(path)
            )
        );

    return schema;
  }

  private TypeName generateRef(
      @Nonnull final ProcessorContext context,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final List<String> path,
      @Nonnull final String ref,
      @Nonnull final String modelName
  ) {
    // TODO: This only handles internal refs...
    final var referencedEntity = Iterables.getLast(Splitter.on('/').split(ref));

    // Get the referenced schema.
    final Schema<?> schema = getSchema(referencedEntity, path);

    // Check if it is a chained reference.
    final var nestedRef = schema.get$ref();
    if (null != nestedRef) {
      // If so, then follow the chain.
      return generateRef(context, annotation, packageName, path, nestedRef, modelName);
    }

    // Otherwise, check if it is an object.
    if (OBJECT.equalsIgnoreCase(schema.getType())) {

      // If it is, then generate a new class for the schema component.
      return generateSchemaComponent(context, modelName, annotation, packageName, List.of(), schema, false);
    }

    // Otherwise, return the generated type from the referenced schema.
    return generate(context, annotation, packageName, path, schema);
  }

  @Nonnull
  private <T> TypeName generateInnerSchema(
      @Nonnull final ProcessorContext context,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final List<String> path,
      @Nonnull final Schema<T> schema
  ) {

    final var baseModelName = path.get(0);
    final var propertyName = innerModelName(path);
    final var modelName = baseModelName + "Inner" + CaseFormats.toPascalCase(propertyName);

    return generateClass(context, annotation, packageName, schema, modelName, List.of(), false);
  }

  @Nonnull
  private String innerModelName(@Nonnull final List<String> path) {
    return ImmutableList.copyOf(path).reverse().stream()
        .filter(part -> !"items".equalsIgnoreCase(part))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("could not find non-item ancestor in path"));
  }

  @Nonnull
  private <T> TypeName generateArray(
      @Nonnull final ProcessorContext context,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final List<String> path,
      @Nonnull final Schema<T> schema
  ) {
    Check.notNull(schema, "schema");
    return ParameterizedTypeName.get(
        ClassName.get(List.class),
        generate(context, annotation, packageName, resolve(path, "items"), schema.getItems())
    );
  }

  @Nonnull
  private <T> TypeName generateScalar(
      @Nonnull final Schema<T> schema
  ) {
    Check.notNull(schema, "schema");

    final var type = schema.getType();
    final var jsonType = JSON_TYPES.get(type);

    Check.that(jsonType != null)
        .otherwise(() -> SimpleMessage.of("Unknown JSON type '{}'", type));

    final var format = schema.getFormat();
    final JavaType javaType;
    if (format == null) {
      javaType = jsonType.type();
    } else {
      javaType = jsonType.format().apply(format);
      Check.that(javaType != null)
          .otherwise(
              () -> SimpleMessage.of("Unknown format '{}' of type '{}'", format, type)
          );
    }

    return javaType.type();
  }

  @Nonnull
  private TypeName generateSchemaComponent(
      @Nonnull final ProcessorContext context,
      @Nonnull final String modelName,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final List<OptionalSuperInterface> superInterfaces,
      @Nonnull final Schema schema,
      final boolean isEntity
  ) {
    return generateClass(context, annotation, packageName, schema, modelName, superInterfaces, isEntity);
  }

  @Nonnull
  private <T> ClassName generateClass(
      @Nonnull final ProcessorContext context,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final Schema<T> schema,
      @Nonnull final String modelName,
      @Nonnull final List<OptionalSuperInterface> superInterfaces,
      final boolean isEntity
  ) {
    final var interfaceName = CaseFormats.toPascalCase(modelName);
    final var className = ClassName.get(packageName + ".models", interfaceName);

    final var generated = TypeSpec.interfaceBuilder(interfaceName)
        .addModifiers(Modifier.PUBLIC)
        .addJavadoc(
            CodeBlock.of(
                Optional.ofNullable(schema.getDescription()).map(English::asSentence).orElse("").trim()
            )
        )
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(ClassName.get(TableModelGenerator.class)))
        ))
        .addAnnotation(
            JavaPoet.annotation(
                Model.class,
                CodeBlock.of("ignoreUnknown=true")
            )
        )
        //        .addAnnotations(modelAnnotations(processedType))
        .addSuperinterface(ParameterizedTypeName.get(ClassName.get(PropertyBasedObject.class), className));

    // Add the model's Ownership Type.
    if (isEntity) {
      generated.addAnnotation(
          JavaPoet.annotation(
              Entity.class,
              CodeBlock.of(
                  "ownership=$T.$L",
                  OwnershipType.class,
                  ApresOpenApiExtensions.ownershipType(schema)
              )
          )
      );
    }

    // Add all optional super interfaces that apply to this schema.
    superInterfaces.stream()
        .filter(record -> record.predicate().test(schema))
        .forEach(record -> generated.addSuperinterface(record.interfaceClass()));

    // Generate all accessors for the given properties.
    final var accessors = properties(
        context, annotation, packageName, List.of(interfaceName), schema.getProperties(), required(schema));

    // Add each access method.
    accessors.forEach(generated::addMethod);

    // Optionally add the Identifiable interface, if an "id" accessor exists.
    accessors.stream()
        .filter(spec -> "id".equalsIgnoreCase(spec.name))
        .findFirst()
        .ifPresent(spec -> generated.addSuperinterface(ParameterizedTypeName.get(ClassName.get(Identifiable.class), spec.returnType)));

    JavaPoet.writeGenerated(
        context.filer(), context::info,
        CompilerMessages.ignoreDuplicates(context),
        generated, className, modelName
    );

    return className;
  }

  @SuppressWarnings("rawtypes")
  @Nonnull
  private List<MethodSpec> properties(
      @Nonnull final ProcessorContext context,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final List<String> path,
      @Nonnull final Map<String, Schema> properties,
      @Nonnull final Collection<String> required
  ) {

    return Loop.map(
        properties.entrySet(),
        entry ->
            property(
                context, annotation, packageName, resolve(path, entry.getKey()), entry.getKey(), entry.getValue(), required
            )
    );
  }

  @Nonnull
  private MethodSpec property(
      @Nonnull final ProcessorContext context,
      @Nonnull final OpenApi annotation,
      @Nonnull final String packageName,
      @Nonnull final List<String> path,
      @Nonnull final String name,
      @Nonnull final Schema<?> schema,
      @Nonnull final Collection<String> required
  ) {

    final var method = MethodSpec.methodBuilder(CaseFormats.toCamelCase(name))
        .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
        .addJavadoc(
            CodeBlock.of(
                Optional.ofNullable(schema.getDescription())
                    .map(English::asSentence)
                    .orElse("")
                    .trim()
            )
        )
        .addAnnotation(
            generatePropertyAnnotation(name, schema)
        )
        .returns(
            generate(context, annotation, packageName, path, schema)
        );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Flag the property as secret if necessary.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (ApresOpenApiExtensions.sensitive(schema)) {
      method.addAnnotation(Secret.class);
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Flag the property as nullable if it is not required.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (required.contains(name)) {
      method.addAnnotation(Nonnull.class);
    } else {
      method.addAnnotation(Nullable.class);
    }

    return method.build();
  }

  @Nonnull
  private List<String> required(@Nonnull final Schema<?> schema) {
    final var required = schema.getRequired();
    return required == null ? List.of() : required;
  }

  @Nonnull
  private List<String> resolve(@Nonnull final List<String> cdr, final String car) {
    return ImmutableList.<String>builder().addAll(cdr).add(car).build();
  }

  @Nonnull
  private static AnnotationSpec generatePropertyAnnotation(@Nonnull final String name, @Nonnull final Schema<?> schema) {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Always include the property name.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final List<CodeBlock> attributes = Lists.newArrayList(
        CodeBlock.of("name=$S", name)
    );

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Flag the property as READ_ONLY if necessary.
    //
    // Note, currently we treat both readOnly: true, and x-apres-calculated: true to imply that the property is readOnly.
    // We are not supporting the PropertyType.COMPUTED attribute yet.  This implies that the calculate logic is defined in the model itself, rather
    // than by the backing data store.  This causes compilation errors if we utilize this annotation.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    if (Default.as(schema.getReadOnly(), false) || ApresOpenApiExtensions.calculated(schema)) {
      attributes.add(
          CodeBlock.of("usage=$T.$L", PropertyUsage.class, PropertyUsage.READ_ONLY)
      );
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Include the description if one is provided.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var description = schema.getDescription();
    if (null != description && !description.isEmpty()) {
      attributes.add(
          CodeBlock.of("description=$S", description.trim())
      );
    }

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Build the annotation.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    return JavaPoet.annotation(
        Property.class,
        attributes.stream().collect(CodeBlock.joining(", "))
    );
  }

  record OptionalSuperInterface(@Nonnull Class<?> interfaceClass, @Nonnull Predicate<Schema<?>> predicate) {}

}
