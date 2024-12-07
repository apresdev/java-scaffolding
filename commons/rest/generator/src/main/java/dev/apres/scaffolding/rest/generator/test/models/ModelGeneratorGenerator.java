package dev.apres.scaffolding.rest.generator.test.models;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import javax.inject.Inject;
import javax.lang.model.element.Modifier;

import com.google.common.base.Ascii;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterSpec;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.TypeSpec.Builder;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.ApresOpenApiExtensions;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.util.CompilerMessages;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Default;

@SuppressWarnings({ "rawtypes", "PMD.AvoidDuplicateLiterals", "PMD.ExcessiveImports", "PMD.GodClass" })
public class ModelGeneratorGenerator implements ModelGenerator {

  private static final String OBJECT = "object";
  private static final String ARRAY = "array";
  private static final String STRING = "string";
  private static final String INTEGER = "integer";
  private static final String NUMBER = "number";
  private static final String BOOLEAN = "boolean";
  private static final String NULL = "null";

  private static final ClassName Generate = ClassName.get("dev.apres.scaffolding.generator.data", "Generate");
  private static final Map<String, CodeBlock> FORMATS = ImmutableMap.<String, CodeBlock>builder()
      .put("date-time", CodeBlock.of("generator.dateTime()"))
      .put("date", CodeBlock.of("generator.date()"))
      .put("time", CodeBlock.of("generator.time()"))
      .put("email", CodeBlock.of("generator.email()"))
      .put("uuid", CodeBlock.of("generator.uuid()"))
      .put("uri", CodeBlock.of("generator.uri()"))
      .put("hostname", CodeBlock.of("generator.hostname()"))
      .put("ipv4", CodeBlock.of("generator.ipv4()"))
      .put("ipv6", CodeBlock.of("generator.ipv6()"))
      .put("ip-address", CodeBlock.of("generator.ipAddress()"))
      .build();
  @Nonnull
  private final Resolver resolver;

  @Inject
  public ModelGeneratorGenerator(@Nonnull final Resolver resolver) {
    this.resolver = resolver;
  }

  @Override
  public void generateModelGenerator(
      @Nonnull final ProcessorContext context,
      @Nonnull final ClassName className,
      @Nonnull final Schema schema
  ) {

    final var builderClassName = ClassName.get(className.packageName(), Messages.format("_{}_Generator", className.simpleName()));

    final var generated = TypeSpec.classBuilder(builderClassName)
        .addJavadoc(
            """
            A generator of {@link $T} models.
            """,
            className
        )
        .addModifiers(Modifier.PUBLIC)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(ClassName.get(ModelGeneratorGenerator.class)))
        ))
        .addMethod(generateModel(className))
        .addMethod(generateModelWithSuppliedGenerator(className, schema));

    addPropertyGenerators(context, className, schema, generated);

    JavaPoet.writeGenerated(
        context.filer(),
        context::info,
        CompilerMessages.ignoreDuplicates(context),
        generated, className, className.simpleName()
    );

  }

  /**
   * Adds a code block that generates a value based on a given schema.
   *
   * <p>Automatically detects $ref instances and resolves the schemas.</p>
   *
   * <p>Automatically detects enums and uses the enum as the source for the generator.</p>
   *
   * <p>Otherwise, determines the best generator base on the schema {@code type}.</p>
   *
   * @param property The property name that is currently being generated.
   * @param className The name of the model that is currently being generated.
   * @param schema The scheme for the property.
   * @return the generated code block.
   */
  @SuppressWarnings("unchecked")
  @Override
  @Nonnull
  public CodeBlock generateValue(
      @Nonnull final ProcessorContext context,
      @Nonnull final String property,
      @Nonnull final ClassName className,
      @Nonnull final Schema schema
  ) {

    final var ref = Default.as(schema.get$ref(), "");
    if (!ref.isEmpty()) {
      // Otherwise, extract the model name and prepare a code block that uses the model generator.
      final var modelName = Iterables.getLast(
          Splitter.on('/').split(schema.get$ref())
      );
      return generateRef(context, property, className, schema, modelName);
    }

    final var enumValues = Default.as(schema.getEnum(), List::of);
    if (!enumValues.isEmpty()) {
      return generateEnum(schema);
    }

    final var examples = ApresOpenApiExtensions.examples(schema);
    if (null != examples) {
      return generateExamples(examples);
    }

    return generateScalar(context, property, className, schema);

  }

  @Nonnull
  private CodeBlock generateScalar(
      @Nonnull final ProcessorContext context,
      @Nonnull final String property,
      @Nonnull final ClassName className,
      @Nonnull final Schema schema
  ) {
    final var type = schema.getType();

    if (OBJECT.equalsIgnoreCase(type)) {
      return generateInner(context, property, className, schema);
    }

    if (ARRAY.equalsIgnoreCase(type)) {
      return generateList(context, property, className, schema);
    }

    if (STRING.equalsIgnoreCase(type)) {
      return generateString(schema);
    }

    if (INTEGER.equalsIgnoreCase(type)) {
      return generateInteger(schema);
    }

    if (NUMBER.equalsIgnoreCase(type)) {
      return generateNumber(schema);
    }

    if (BOOLEAN.equalsIgnoreCase(type)) {
      return generateBoolean();
    }

    if (NULL.equalsIgnoreCase(type)) {
      return CodeBlock.of(NULL);
    }

    throw new UnsupportedOperationException(
        Messages.format("unsupported data type [{}]", schema.getType())
    );

  }

  /**
   * Adds a code block that generates a string from a given format.
   *
   * @param format the format use as the generator.
   * @return the generated code block.
   */
  @SuppressWarnings("PMD.CyclomaticComplexity")
  @Nonnull
  private CodeBlock generateFormat(
      @Nonnull final String format
  ) {
    return Optional.ofNullable(
            FORMATS.get(Ascii.toLowerCase(format))
        )
        .orElseThrow(
            () -> new UnsupportedOperationException(
                Messages.format("unsupported format detected [{}]", format)
            )
        );
  }

  @SuppressWarnings("unchecked")
  private void addPropertyGenerators(
      @Nonnull final ProcessorContext context,
      @Nonnull final ClassName className, final @Nonnull Schema schema, final Builder generated
  ) {
    final Map<String, Schema> properties = Default.as(schema.getProperties(), Map::of);
    final var required = Default.as(schema.getRequired(), List::of);
    final List<List<String>> requiredOneOf = ApresOpenApiExtensions.requiresOneOf(schema);

    // Create a set of properties that are potentially required.
    // This includes all properties that are required or are included in at least one requiresOneOf scenario.
    final var potentiallyRequired = Sets.newHashSet(required);
    requiredOneOf.forEach(potentiallyRequired::addAll);

    properties.keySet().stream()
        .map(
            property -> propertyGenerator(
                context,
                className,
                property,
                properties.get(property),
                potentiallyRequired.contains(property)
            )
        )
        .forEach(generated::addMethod);
  }

  private MethodSpec propertyGenerator(
      @Nonnull final ProcessorContext context,
      @Nonnull final ClassName className, @Nonnull final String property, @Nonnull final Schema schema,
      final boolean required
  ) {
    final var modelBuilderClass = ClassName.get(
        className.packageName(),
        Messages.format("_{}.Builder", className.simpleName())
    );

    final var generated = MethodSpec.methodBuilder(Messages.format("generate{}", CaseFormats.toPascalCase(property)))
        .addModifiers(Modifier.STATIC)
        .addJavadoc(
            """
            Generates the $L $S property.

            @param builder    The model builder
            @param generator  The value generator
            """,
            required ? "required" : "optional",
            Ascii.toLowerCase(CaseFormats.toTitleCase(property))
        )
        .addParameter(
            ParameterSpec.builder(modelBuilderClass, "builder")
                .addAnnotation(Nonnull.class)
                .addModifiers(Modifier.FINAL)
                .build()
        )
        .addParameter(
            ParameterSpec.builder(Generate, "generator")
                .addAnnotation(Nonnull.class)
                .addModifiers(Modifier.FINAL)
                .build()
        );

    if (!required) {
      generated.addComment("This is an optional property, so we will occasionally omit it");
      generated.beginControlFlow("if( generator.bool() )");
    }

    generated.addStatement(
        Messages.format("builder.{}($L)", CaseFormats.toCamelCase(property)),
        generateValue(context, property, className, schema)
    );

    if (!required) {
      generated.endControlFlow();
    }

    return generated.build();
  }

  private MethodSpec generateModel(
      @Nonnull final ClassName className
  ) {
    return MethodSpec.methodBuilder("generate")
        .addJavadoc(
            """
            Generates a new {@link $T}.

            <p>Each property has a random value assigned according to the property's schema definition.</p>
            """,
            className
        )
        .addAnnotation(Nonnull.class)
        .addModifiers(Modifier.FINAL, Modifier.PUBLIC, Modifier.STATIC)
        .returns(className)
        .addStatement("return generate(new $T($T.nanoTime()))", Generate, System.class)
        .build();
  }

  @SuppressWarnings("unchecked")
  private MethodSpec generateModelWithSuppliedGenerator(
      @Nonnull final ClassName className,
      @Nonnull final Schema schema
  ) {
    final var modelClass = ClassName.get(
        className.packageName(),
        Messages.format("_{}", className.simpleName())
    );

    final var methodBuilder = MethodSpec.methodBuilder("generate")
        .addJavadoc(
            """
            Generates a new {@link $T}.

            <p>Each property has a random value assigned according to the property's schema definition.</p>

            @param generator  used to generate random values
            """,
            className
        )
        .addAnnotation(Nonnull.class)
        .addModifiers(Modifier.FINAL, Modifier.PUBLIC, Modifier.STATIC)
        .addParameter(
            ParameterSpec.builder(Generate, "generator", Modifier.FINAL)
                .addAnnotation(Nonnull.class)
                .build()
        )
        .returns(className)
        .addStatement("final var builder = $T.builder()", modelClass)
        .addCode("\n");

    final List<List<String>> requiresOneOf = ApresOpenApiExtensions.requiresOneOf(schema);
    final var scenarioProperties = Sets.newHashSet();
    requiresOneOf.forEach(scenarioProperties::addAll);

    final Map<String, Schema> properties = Optional.ofNullable(schema.getProperties()).orElse(Map.of());

    // Add all properties that are not part of a requiresOneOf.
    properties.keySet()
        .stream()
        .filter(property -> !scenarioProperties.contains(property))
        .forEach(
            property ->
                methodBuilder.addStatement(
                    Messages.format("generate{}(builder, generator)", CaseFormats.toPascalCase(property))
                )
        );

    // Generate the requiresOneOf scenarios.
    generateRequiresOneOf(requiresOneOf, methodBuilder);

    return methodBuilder
        .addCode("\n")
        .addStatement("return builder.build()", className)
        .build();
  }

  /**
   * Adds a code block to generate an object from an inner class.
   *
   * @param property The property name that is currently being generated.
   * @param className The name of the model that is currently being generated.
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generateInner(
      @Nonnull final ProcessorContext context,
      @Nonnull final String property,
      @Nonnull final ClassName className,
      @Nonnull final Schema schema
  ) {

    final var innerClassName = Messages.format("{}Inner{}", className.simpleName(), CaseFormats.toPascalCase(property));

    generateModelGenerator(
        context,
        ClassName.get(className.packageName(), innerClassName),
        schema
    );

    return generateFromGenerator(
        className,
        innerClassName
    );
  }

  /**
   * Adds code to generate a value from ta $ref.
   *
   * <p>Resolves the reference. If it's an object then it must be another model class, so use that model's generator.  If not, generate the value
   * from the referenced schema.</p>
   *
   * @param property The property name that is currently being generated.
   * @param className The name of the model that is currently being generated.
   * @param schema The scheme for the property.
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generateRef(
      @Nonnull final ProcessorContext context,
      @Nonnull final String property,
      @Nonnull final ClassName className,
      @Nonnull final Schema schema,
      @Nonnull final String modelName
  ) {
    final var resolved = Optional.ofNullable(resolver.resolve(schema))
        .orElseThrow(() -> new IllegalStateException("resolved schema should not be null"));

    final var nestedRef = resolved.get$ref();
    if (null != nestedRef) {
      return generateRef(context, property, className, resolved, modelName);
    }

    // If it's not an object, just generate from the schema.
    if (!OBJECT.equalsIgnoreCase(resolved.getType())) {
      return generateValue(context, property, className, resolved);
    }

    generateModelGenerator(
        context,
        ClassName.get(className.packageName(), modelName),
        Objects.requireNonNull(resolved)
    );

    return generateFromGenerator(className, modelName);

  }

  /**
   * Adds a code block that randomly selects an item from the list of enumerated values.
   *
   * @param schema The scheme for the property.
   * @return the generated code block.
   */
  @SuppressWarnings({ "unchecked" })
  @Nonnull
  private CodeBlock generateEnum(
      @Nonnull final Schema schema
  ) {
    final var items = Optional.ofNullable(schema.getEnum())
        .orElseThrow(() -> new IllegalStateException("enum values should not have been null"));

    final var type = schema.getType();

    if (STRING.equalsIgnoreCase(type)) {
      return CodeBlock.of(
          "generator.getRandom($T.of($L))",
          List.class,
          items.stream()
              .map(item -> CodeBlock.of("$S", item))
              .collect(CodeBlock.joining(", "))
      );
    }

    if (INTEGER.equalsIgnoreCase(type)) {
      return CodeBlock.of(
          "generator.getRandom($T.of($L))",
          List.class,
          items.stream()
              .map(item -> CodeBlock.of("$LL", item))
              .collect(CodeBlock.joining(", "))
      );
    }

    if (NUMBER.equalsIgnoreCase(type)) {
      return CodeBlock.of(
          "generator.getRandom($T.of($L))",
          List.class,
          items.stream()
              .map(item -> CodeBlock.of("$T.valueOf($L)", BigDecimal.class, item))
              .collect(CodeBlock.joining(", "))
      );
    }

    return CodeBlock.of(
        "generator.getRandom($T.of($L))",
        List.class,
        items.stream()
            .map(item -> CodeBlock.of("$L", item))
            .collect(CodeBlock.joining(", "))
    );
  }

  /**
   * Adds a code block that randomly selects an item from the list of enumerated examples.
   *
   * @param examples The examples for the property.
   * @return the generated code block.
   */
  @Nonnull
  private <T> CodeBlock generateExamples(
      @Nonnull final List<T> examples
  ) {
    return CodeBlock.of(
        "generator.getRandom($T.of($L))",
        List.class,
        examples.stream()
            .map(item -> {
              if (item instanceof String) {
                return CodeBlock.of("$S", item);
              }

              return CodeBlock.of("$L", item);
            })
            .collect(CodeBlock.joining(", "))
    );
  }

  /**
   * Adds a code block that generates a random sized list of values.
   *
   * <p>The list size is controlled by the minItems and maxItems properties, which default to 0 and 10 respectively if not defined.</p>
   *
   * @param property The property name that is currently being generated.
   * @param className The name of the model that is currently being generated.
   * @param schema The scheme for the property.
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generateList(
      @Nonnull final ProcessorContext context,
      @Nonnull final String property,
      @Nonnull final ClassName className,
      @Nonnull final Schema schema
  ) {
    final var minItems = Default.as(schema.getMinItems(), 0);
    final var maxItems = Default.as(schema.getMaxItems(), 10);

    return CodeBlock.of(
        "$T.rangeClosed(0, generator.integer($LL, $LL).longValue()).mapToObj(i -> $L).collect($T.toList())",
        LongStream.class,
        maxItems, minItems,
        generateValue(context, property, className, schema.getItems()),
        Collectors.class
    );
  }

  /**
   * Adds a code block that generates a random string.
   *
   * <p>If a pattern is defined, then a random value that matches the given pattern is generated.</p>
   *
   * <p>If a format is defined, then a format specific value is generated.</p>
   *
   * <p>Otherwise, a random lorum ipsum string is generated.  The length of the string the minLength and maxLength properties, which default to 0 and
   * {@link Short#MAX_VALUE} respectively if not defined.</p>
   *
   * @param schema The scheme for the property.
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generateString(
      @Nonnull final Schema schema
  ) {

    final var pattern = schema.getPattern();
    if (null != pattern) {
      return generatePattern(pattern);
    }

    final var format = schema.getFormat();
    if (null != format) {
      return generateFormat(format);
    }

    return CodeBlock.of(
        "generator.string($L, $L)",
        schema.getMaxLength(),
        schema.getMinLength()
    );
  }

  /**
   * Adds a code block that generates a random integer.
   *
   * <p>Generates a random integer based on the given minimum (default 0), maximum (default {@link Integer#MAX_VALUE}, and multipleOf (default
   * 1).</p>
   *
   * @param schema The scheme for the property.
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generateInteger(
      @Nonnull final Schema schema
  ) {
    return CodeBlock.of(
        "generator.integer($L, $L, $L)",
        Optional.ofNullable(schema.getMaximum()).map(x -> CodeBlock.of("$LL", x.longValue())).orElse(null),
        Optional.ofNullable(schema.getMinimum()).map(x -> CodeBlock.of("$LL", x.longValue())).orElse(null),
        Optional.ofNullable(schema.getMultipleOf()).map(x -> CodeBlock.of("$LL", x.longValue())).orElse(null)
    );
  }

  /**
   * Adds a code block that generates a random number.
   *
   * <p>Generates a random integer based on the given minimum (default 0.0), maximum (default {@link Double#MAX_VALUE}, and multipleOf (default
   * 1.0).</p>
   *
   * @param schema The scheme for the property.
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generateNumber(
      @Nonnull final Schema schema
  ) {
    return CodeBlock.of(
        "$T.valueOf(generator.decimal($L, $L, $L))",
        BigDecimal.class,
        Optional.ofNullable(schema.getMaximum()).map(x -> CodeBlock.of("$L", x.doubleValue())).orElse(null),
        Optional.ofNullable(schema.getMinimum()).map(x -> CodeBlock.of("$L", x.doubleValue())).orElse(null),
        Optional.ofNullable(schema.getMultipleOf()).map(x -> CodeBlock.of("$L", x.doubleValue())).orElse(null)
    );
  }

  /**
   * Adds a code block that generates a random boolean value.
   *
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generateBoolean() {
    return CodeBlock.of("generator.bool()");
  }

  /**
   * Adds a code block that generates a string from a given regular expression.
   *
   * @param regex The regular expression to use as the generator.
   * @return the generated code block.
   */
  @Nonnull
  private CodeBlock generatePattern(
      @Nonnull final String regex
  ) {
    return CodeBlock.of("generator.pattern($S)", regex);
  }

  /**
   * Generates the requiresOneOf scenarios.
   *
   * <p>requiresOneOf defines a set of scenarios, where one and only one of the scenarios must be true.  Each scenario defines a set of properties
   * that are required to be set.  Note, the scenarios can overlap, i.e. A, A and B, or A and B and C.
   *
   * <p>The generate creates a random switch, based on the number of scenarios, then each case statement generates the set of required properties for
   * the given scenario.
   *
   * @param requiresOneOf The collection of scenarios.
   * @param methodBuilder The method builder.
   */
  private static void generateRequiresOneOf(final List<List<String>> requiresOneOf, final MethodSpec.Builder methodBuilder) {

    if (requiresOneOf.isEmpty()) {
      return;
    }

    methodBuilder.addCode("\n");

    // Switch on the number of scenarios.
    methodBuilder.addCode("switch ( generator.integer($LL, 0L).intValue() ) {\n$>", requiresOneOf.size() - 1);
    for (var i = 0; i < requiresOneOf.size(); i++) {

      // Generate the current scenario
      methodBuilder.addCode("case $L: {\n$>", i);
      for (var property : requiresOneOf.get(i)) {
        methodBuilder.addStatement(
            Messages.format("generate{}(builder, generator)", CaseFormats.toPascalCase(property))
        );
      }
      methodBuilder.addCode("break;\n", i);
      methodBuilder.addCode("$<}\n", i);

    }

    methodBuilder.addCode("$<};\n", requiresOneOf.size());

  }

  /**
   * Adds a code block that generates another model value.
   *
   * @param className The name of the model that is currently being generated.
   * @param model The name of the model to generate.
   * @return the generated code block.
   */
  @Nonnull
  private static CodeBlock generateFromGenerator(
      @Nonnull final ClassName className,
      @Nonnull final String model
  ) {
    final var entityClass = ClassName.get(
        className.packageName(),
        Messages.format("_{}_Generator", model)
    );

    return CodeBlock.of("$T.generate(generator)", entityClass);
  }

}
