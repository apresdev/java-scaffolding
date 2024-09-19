package dev.apres.scaffolding.rest.generator.test.cases;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import javax.inject.Inject;
import javax.lang.model.element.Modifier;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeSpec;
import io.swagger.v3.core.util.Yaml31;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.Unresolved;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.schema.SchemaCopier;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.test.models.ModelGeneratorGenerator;
import dev.apres.scaffolding.rest.generator.util.CompilerMessages;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;

@SuppressWarnings({ "rawtypes", "PMD.ExcessiveImports" })
    /* default */ class IntegrationTestGeneratorImpl implements IntegrationTestGenerator {

  @Nonnull
  private static final ClassName TestTableConnector = ClassName.get("dev.apres.scaffolding.db.table", "TestTableConnector");
  @Nonnull
  private static final ClassName TestResource = ClassName.get("dev.apres.scaffolding.rest.javalin", "TestResource");

  @Nonnull
  private final Map<Action, TestGenerator> generators;
  @Nonnull
  private final OpenApiProvider openApiProvider;
  @Nonnull
  private final ModelGeneratorGenerator modelGenerator;
  @Nonnull
  private final Resolver resolver;
  @Nonnull
  private final OperationIndex operationIndex;

  @Inject
    /* default */  IntegrationTestGeneratorImpl(
      @Unresolved @Nonnull final OpenApiProvider openApiProvider,
      @Nonnull final ModelGeneratorGenerator modelGenerator,
      @Nonnull final OperationIndex operationIndex,
      @Nonnull final Resolver resolver,
      @Nonnull final Set<TestGenerator> generators
  ) {
    this.openApiProvider = openApiProvider;
    this.modelGenerator = modelGenerator;
    this.operationIndex = operationIndex;
    this.resolver = resolver;

    this.generators = generators.stream()
        .collect(
            ImmutableMap.toImmutableMap(
                TestGenerator::action,
                Function.identity()
            )
        );
  }

  @Override
  public void generate(
      @Nonnull final TestGeneratorContext context
  ) {

    // Generate each test interface.
    context.index().keySet()
        .forEach(key -> generateEntityInterface(context, key, context.index().get(key)));

    // Generate the uber interface
    generateUberInterface(context);
  }

  private void generateUberInterface(
      @Nonnull final TestGeneratorContext context
  ) {
    final var interfaceName = ClassName.get(
        context.packageName(),
        Messages.format("_{}", context.className())
    );

    final var generated = TypeSpec.interfaceBuilder(interfaceName)
        .addJavadoc(
            """
            Provides a suite of tests that tests all resource operations on all known models.
            """,
            interfaceName
        )
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(ClassName.get(IntegrationTestGeneratorImpl.class)))
        ));

    context.index().keySet()
        .forEach(entity -> generated.addSuperinterface(interfaceClass(context, entity)));

    JavaPoet.writeGenerated(
        context.processorContext().filer(),
        context.processorContext()::info,
        CompilerMessages.ignoreDuplicates(context.processorContext()),
        generated, interfaceName, interfaceName.simpleName()
    );

  }

  private void generateEntityInterface(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final String entity,
      @Nonnull final Collection<OpenApi.Operation> operationCollection
  ) {
    final var interfaceName = interfaceClass(context, entity);

    final var generated = TypeSpec.interfaceBuilder(interfaceName)
        .addJavadoc(
            """
            Provides a suite of tests that tests all resource operations that apply to the {@link $T} model.
            """,
            interfaceName
        )
        .addSuperinterface(TestTableConnector)
        .addSuperinterface(TestResource)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(ClassName.get(IntegrationTestGeneratorImpl.class)))
        ))
        .addMethod(getSchema(entity));

    operationCollection
        .stream()
        .map(operation -> generateOperationTest(context, entity, operation))
        .forEach(generated::addMethod);

    // Generate the models needs for the test cases.
    generateModel(context, entity);

    // Generate the input model if and only if the model exists.
    final var inputEntity = entity + "Input";
    if (openApiProvider.get().getComponents().getSchemas().containsKey(inputEntity)) {
      generateModel(context, inputEntity);
    }

    JavaPoet.writeGenerated(
        context.processorContext().filer(),
        context.processorContext()::info,
        CompilerMessages.ignoreDuplicates(context.processorContext()),
        generated, interfaceName, interfaceName.simpleName()
    );
  }

  private void generateModel(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final String entity
  ) {
    final var schema = openApiProvider.get().getComponents().getSchemas().get(entity);
    Check.that(null != schema)
        .otherwise(() -> SimpleMessage.of("schema [{}] was not defined", entity));

    this.modelGenerator.generateModelGenerator(
        context.processorContext(),
        ClassName.get(context.packageName() + ".models", entity),
        schema
    );
  }

  private MethodSpec getSchema(
      @Nonnull final String entity
  ) {
    final var generated = MethodSpec.methodBuilder(Messages.format("get{}Schema", CaseFormats.toPascalCase(entity)))
        .addAnnotation(Nonnull.class)
        .addModifiers(Modifier.DEFAULT, Modifier.PUBLIC)
        .returns(String.class);

    final var schema = fullyResolve(
        new Schema()
            .$ref("#/components/schema/" + CaseFormats.toPascalCase(entity))
    );

    // We need to fully resolve everything in the schema first
    final var yamlSchema = Yaml31.pretty(schema);

    generated.addStatement("return $S", yamlSchema);

    return generated.build();
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  private Schema fullyResolve(@Nonnull final Schema schema) {
    if (!Default.as(schema.get$ref(), "").isEmpty()) {
      return fullyResolve(
          Objects.requireNonNull(
              resolver.resolve(schema)
          )
      );
    }

    final var copy = SchemaCopier.copy(schema);

    final var properties = copy.getProperties();
    if (null != properties) {
      final Set<String> keys = ImmutableSet.copyOf(properties.keySet());
      keys.forEach(property -> copy.addProperty(property, fullyResolve((Schema) properties.get(property))));
    }

    final var items = copy.getItems();
    if (null != items) {
      copy.setItems(fullyResolve(items));
    }

    return copy;
  }

  @Nonnull
  private ClassName interfaceClass(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final String entity
  ) {
    return ClassName.get(
        context.packageName(),
        Messages.format("_Test{}", CaseFormats.toPascalCase(entity))
    );
  }

  private MethodSpec generateOperationTest(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final String entity,
      @Nonnull final OpenApi.Operation operation
  ) {
    final var op = operationIndex.getPathOperation(operation);

    return Optional.ofNullable(
            this.generators.get(operation.action())
        )
        .orElseThrow(
            () -> new InvalidArgumentException(Messages.format("unsupported action {}", operation.action()))
        )
        .generate(context, entity, op);
  }

}
