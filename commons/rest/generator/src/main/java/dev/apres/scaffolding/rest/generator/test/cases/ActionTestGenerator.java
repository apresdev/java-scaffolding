package dev.apres.scaffolding.rest.generator.test.cases;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.lang.model.element.Modifier;

import com.google.common.base.Splitter;
import com.google.common.hash.Hashing;
import com.google.re2j.Pattern;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.source.table.BaseOperationGenerator;
import dev.apres.scaffolding.rest.generator.source.table.TableKeyGenerator;
import dev.apres.scaffolding.rest.generator.test.models.ModelGenerator;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Default;

/* default */ abstract class ActionTestGenerator implements TestGenerator {

  private static final Pattern PATH_PARAMETER = Pattern.compile("^\\{.+\\}$");

  protected static final ClassName Generate = ClassName.get("dev.apres.scaffolding.generator.data", "Generate");
  protected static final ClassName Assertions = ClassName.get("org.junit.jupiter.api", "Assertions");
  protected static final ClassName Test = ClassName.get("org.junit.jupiter.api", "Test");
  protected static final ClassName TestResource = ClassName.get("dev.apres.scaffolding.rest.javalin", "TestResource");
  @Nonnull
  protected final Resolver resolver;
  @Nonnull
  protected final ModelGenerator modelGenerator;
  @Nonnull
  private final Action action;

  protected ActionTestGenerator(
      @Nonnull final Action action,
      @Nonnull final Resolver resolver,
      @Nonnull final ModelGenerator modelGenerator
  ) {
    this.action = action;
    this.resolver = resolver;
    this.modelGenerator = modelGenerator;
  }

  protected abstract CodeBlock testHarness(
      @Nonnull TestGeneratorContext context,
      @Nonnull PathOperation operation,
      @Nonnull String entity,
      @Nonnull ClassName outputClass,
      @Nonnull ClassName inputClass
  );

  protected abstract String methodName(@Nonnull String entity);

  protected abstract CodeBlock javaDoc(@Nonnull ClassName outputClass);

  @Override
  @Nonnull
  public Action action() {
    return this.action;
  }

  @Override
  @Nonnull
  public MethodSpec generate(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final String entity,
      @Nonnull final PathOperation operation
  ) {
    final var outputClass = outputClass(context, entity);
    final var inputClass = inputClass(context, entity);
    final var methodName = methodName(entity);

    final var generated = MethodSpec.methodBuilder(methodName)
        .addJavadoc(javaDoc(outputClass))
        .addAnnotation(Test)
        .addModifiers(Modifier.DEFAULT, Modifier.PUBLIC)
        .addException(Exception.class);

    generated.addComment("Generate the input parameters");
    generated.addStatement(generatorFrom(methodName));

    final var paramIds = extractPathParameters(operation.path()).stream()
        .filter(paramId -> BaseOperationGenerator.isNaturalIdentifier(resolver, entity)
                           || !paramId.equalsIgnoreCase(Messages.format("{}Id", entity)))
        .toList();

    generatePathParameters(context, paramIds, operation.operation(), entity)
        .forEach(generated::addStatement);

    final var before = preConditions(context, operation, entity, outputClass, inputClass);
    if (null != before) {
      generated.addCode(before);
      generated.addCode("\n");
    }

    generated.addCode(testHarness(context, operation, entity, outputClass, inputClass));
    generated.addCode("\n");

    final var after = postConditions(context, operation, entity, outputClass, inputClass);
    if (null != after) {
      generated.addCode(after);
      generated.addCode("\n");
    }

    return generated.build();
  }

  @Nonnull
  protected ClassName outputClass(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final String entity
  ) {

    return ClassName.get(
        context.packageName() + ".models",
        CaseFormats.toPascalCase(entity)
    );
  }

  @Nonnull
  protected ClassName generatorClass(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final ClassName baseClass
  ) {

    return ClassName.get(
        context.packageName() + ".models",
        Messages.format("_{}_Generator", CaseFormats.toPascalCase(baseClass.simpleName()))
    );
  }

  @SuppressWarnings("rawtypes")
  @Nonnull
  protected ClassName inputClass(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final String entity
  ) {

    // The default input class should be the <entity>Input schema; however, if no input schema exists then we still want to be able to generate test
    // models, so we should use the output model instead.
    var inputClassName = Messages.format("{}Input", CaseFormats.toPascalCase(entity));
    try {
      // For now, the best way to check if the input model exists is to attempt to resolve a schema reference to it.
      this.resolver.resolve(new Schema().$ref(Messages.format("#/components/schemas/{}", inputClassName)));
    } catch (final InvalidArgumentException e) {
      // If the resolver could not find the input entity then we should use the output entity.  This is suboptimal as it doesn't fully represent the
      // entity lifecycle; however, for the purposes of testing, it should be sufficient.  The biggest concern is that the mutation timestamps may be
      // generated and passed into the createTableItem.  The table connector must ensure that these values are overridden/deleted correctly.
      inputClassName = CaseFormats.toPascalCase(entity);
    }

    return ClassName.get(
        context.packageName() + ".models",
        inputClassName
    );
  }

  @Nonnull
  protected String convertPathToMessageFormat(@Nonnull final String path) {
    return StreamSupport.stream(Splitter.on('/').split(path).spliterator(), false)
        .map(part -> {
          if (PATH_PARAMETER.matcher(part).matches()) {
            return "{}";
          }

          return part;
        })
        .collect(Collectors.joining("/"));
  }

  @Nonnull
  protected List<String> extractPathParameters(@Nonnull final String path) {
    return StreamSupport.stream(Splitter.on('/').split(path).spliterator(), false)
        .map(part -> {
          if (PATH_PARAMETER.matcher(part).matches()) {
            return part.substring(1, part.length() - 1);
          }

          return "";
        })
        .filter(s -> !s.isEmpty())
        .toList();
  }

  @Nonnull
  protected Stream<CodeBlock> generatePathParameters(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final List<String> paramIds,
      @Nonnull final Operation operation,
      @Nonnull final String entity
  ) {

    return paramIds.stream().map(paramId -> {
      final var schema = resolver.resolve(
          operation.getParameters().stream()
              .map(resolver::resolve)
              .filter(Objects::nonNull)
              .filter(parameter -> Default.as(parameter.getName(), "").equalsIgnoreCase(paramId))
              .map(parameter -> resolver.resolve(parameter.getSchema()))
              .filter(Objects::nonNull)
              .findAny()
              .orElseThrow(
                  () -> new InvalidArgumentException(
                      Messages.format(
                          "could not find parameter {} in operation {}",
                          paramId, operation.getOperationId()
                      )
                  )
              )
      );

      return CodeBlock.of(
          "final var $L = $L",
          paramId,
          modelGenerator.generateValue(context.processorContext(), paramId, inputClass(context, entity), Objects.requireNonNull(schema))
      );
    });
  }

  /**
   * Creates a {@link CodeBlock} that instantiates a new local {@code  Generate} instance in the test method.
   *
   * <p>The {@code Generate} is created with a fixed seed to improve repeatability of testing.  The seed is derived from the test method name
   * which must be unique within the integration test.  Give each test case a unique seed may help to avoid collisions between tests if two or most
   * tests attempt to create the same type of value.</p>
   *
   * @param methodName The name of the method, used to derive the seed for the generator.
   * @return the code block that instantiates a new local {@code Generate}.
   */
  @Nonnull
  protected CodeBlock generatorFrom(@Nonnull final String methodName) {

    // Note, the hash does not need to be cryptographically secure, we just want a "reasonable" expectation of collision avoidance here, hence the use
    // of farmHashFingerprint64, it gives us a 64-bit long hash code, which is perfect for the random seed.
    return CodeBlock.of(
        "final var generator = new $T($LL)",
        Generate,
        Hashing.farmHashFingerprint64().hashUnencodedChars(methodName).asLong()
    );
  }

  /**
   * Generates a table key used to store items in a {@link dev.apres.scaffolding.db.table.TableDbConnector}.
   *
   * @param context the execution context for the test generator.
   * @param entity the name of the entity under test
   * @param paramIds the collection of parameter identifier names
   * @return the code block that generates a new table key.
   */
  @SuppressWarnings("rawtypes")
  protected CodeBlock generateTableKey(
      final @Nonnull TestGeneratorContext context,
      final @Nonnull String entity,
      final List<String> paramIds
  ) {
    final var schema = resolver.resolve(
        new Schema()
            .$ref("#/components/schema/" + CaseFormats.toPascalCase(entity))
    );

    final var collection = TableKeyGenerator.generate(
        Objects.requireNonNull(schema),
        paramIds.stream().map(s -> CaseFormats.toPascalCase(s.substring(0, s.length() - 2))),
        () -> CodeBlock.of("tenant()"),
        () -> CodeBlock.of("user()"),
        s -> CodeBlock.of(Messages.format("{}Id.toString()", CaseFormats.toCamelCase(s)))
    );

    return CodeBlock.of(
        """
        // Generate a collection identifier for the table
        $L;
        """,
        collection
    );
  }

  protected CodeBlock createTableItem(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    final var paramIds = extractPathParameters(operation.path()).stream()
        .filter(paramId -> !paramId.equalsIgnoreCase(entity + "Id"))
        .toList();

    // Add the code to generate the table key
    final var tableKey = generateTableKey(context, entity, paramIds);

    final var pathParams = extractPathParameters(operation.path());
    final var isSingleton = pathParams.stream().anyMatch(paramId -> !paramId.equalsIgnoreCase(entity + "Id"));
    final CodeBlock idProvider;
    if (BaseOperationGenerator.isNaturalIdentifier(resolver, entity)) {
      idProvider = CodeBlock.of("final $T<$T, ?> idProvider = entity -> $LId", Function.class, inputClass, CaseFormats.toCamelCase(entity));
    } else if (isSingleton) {
      final var lastParam = paramIds.get(paramIds.size() - 1);
      idProvider = CodeBlock.of("final $T<$T, ?> idProvider = entity -> $L", Function.class, inputClass, CaseFormats.toCamelCase(lastParam));
    } else {
      idProvider = CodeBlock.of("final $T<$T, ?> idProvider = $T::defaultIdentifier", Function.class, inputClass, TableDbConnector.class);
    }

    return
        CodeBlock.of(
            """
            $L

            final var createInput = $T.generate(generator);
            $L;

            // Add the item directly to the database.
            final var created = createTableItem(
                "",
                $T.class,
                collection,
                $T.class,
                createInput,
                idProvider
            );

            """.trim(),
            tableKey,
            generatorClass(context, inputClass),
            idProvider,
            outputClass,
            inputClass
        );

  }

  @SuppressWarnings("PMD.EmptyMethodInAbstractClassShouldBeAbstract")
  @Nullable
  protected CodeBlock preConditions(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    return null;
  }

  @SuppressWarnings("PMD.EmptyMethodInAbstractClassShouldBeAbstract")
  @Nullable
  protected CodeBlock postConditions(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    return null;
  }

}
