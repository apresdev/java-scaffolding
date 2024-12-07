package dev.apres.scaffolding.rest.generator;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Generated;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;

import com.google.auto.service.AutoService;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.TypeSpec;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.annotproc.ProcessorException;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.OpenApi.Implementation;
import dev.apres.scaffolding.rest.generator.OpenApi.Operation;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.operation.matchers.PathOperationMatchers;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;

// generates a class with the @OpenApi annotation listing the operations to be generated based on the operations listed in the specification file
// defined by the @DataOperations annotation.
@SupportedAnnotationTypes("dev.apres.scaffolding.rest.generator.DataOperations")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
@SuppressWarnings("PMD.ExcessiveImports")
public class DataOperationsProcessor extends AbstractProcessor {

  private static final String OPERATIONS_KEY = "operations";
  private static final String REPORTS_KEY = "reports";

  private static final String NAME_PATTERN = "_{}_DataOperations";

  @Override
  @SuppressWarnings("PMD.GuardLogStatement")
  public boolean process(final Set<? extends TypeElement> annotations, final RoundEnvironment roundEnv) {
    final ProcessorContext context = new ProcessorContext(processingEnv);
    for (final Element element : roundEnv.getElementsAnnotatedWith(DataOperations.class)) {
      context.info(SimpleMessage.of("DataOperationsProcessor - Processing {}", element));
      try {
        process(context, (TypeElement) element);
      } catch (final InvalidArgumentException | ProcessorException e) {
        context.error(e.message());
      }
    }

    return true;
  }

  private Stream<OperationDescriptor> processTable(
      @Nonnull final Table table, final OperationIndex index,
      @Nonnull final Resolver resolver
  ) {

    final var entityMatcher = PathOperationMatchers.entityMatcher(table);
    if (null == entityMatcher) {
      return Stream.empty();
    }

    final var matcher = PathOperationMatchers.pathOperationMatcher(index, table, resolver);

    return index.operations()
        .filter(matcher::predicate)
        .map(pathOperation -> (OperationDescriptor) _OperationDescriptor.builder()
            .operationId(pathOperation.operation().getOperationId())
            .operation(matcher.actionResolver(pathOperation))
            .entity(matcher.entityResolver(pathOperation))
            .build()
        )
        .filter(desc -> entityMatcher.test(desc.entity()));
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private void process(final ProcessorContext context, final TypeElement type) {
    final ProcessedType<DataOperations> processedType = new ProcessedType<>(type, DataOperations.class);
    final DataOperations annotation = processedType.annotation();
    final String operations = annotation.operations();

    final String operationsResource = context.copyToResource(type, operations);

    final var component = DaggerGeneratorComponent.builder().build();
    final var specFile = context.projectPath().resolve(annotation.openApiSpec()).toAbsolutePath().toFile();
    component.fullyResolvedApi().configure(specFile);
    component.unresolvedApi().configure(specFile);

    final OperationIndex index = component.operationIndex();

    // @OpenApi(
    //   spec = "openapi.json",
    //   queries = "com/company/operations.yaml",
    //   implementation = OpenApi.Implementation.JDBC,
    //   operations = {
    //     @OpenApi.Operation("myFirstOperation"),
    //     @OpenApi.Operation("mySecondOperation"),
    //     ...
    //   }
    // )
    // interface _MyOperation_DataOperations {}
    final ClassName name = JavaPoet.generatedClassFrom(ClassName.get(type), NAME_PATTERN);
    final Serde yaml = context.singleton(YamlComponent.SINGLETON_NAME, () -> DaggerYamlComponent.create().serde());
    final Map<String, Object> content = yaml.deserialize(new StreamSerializedInput(IoSuppliers.input(context.projectPath().resolve(operations))));
    final TypeSpec.Builder generated = TypeSpec.interfaceBuilder(name)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(processedType.name(), ClassName.get(DataOperationsProcessor.class)))
        ))
        .addAnnotation(AnnotationSpec.builder(OpenApi.class)
                           .addMember("spec", "$S", annotation.openApiSpec())
                           .addMember("queries", "$S", operationsResource)

                           // todo configure implementation
                           .addMember("implementation", "$T.JDBC", ClassName.get(Implementation.class))

                           .addMember("operations", JavaPoet.arrayInitializer(
                               keys(content, OPERATIONS_KEY),
                               operation -> CodeBlock.of("\n  @$T($S)", Operation.class, operation)
                           ))
                           .addMember("reportEndpoint", "$S", annotation.reportEndpoint())
                           .addMember("reports", JavaPoet.arrayInitializer(
                               keys(content, REPORTS_KEY),
                               operation -> CodeBlock.of("\n  @$T($S)", Operation.class, operation)
                           ))

                           .addMember("sources", JavaPoet.arrayInitializer(
                               Arrays.stream(annotation.sources()),
                               source -> this.compileSource(source, index, component.resolver())
                           ))
                           .build());

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, generated, name, processedType);
  }

  @SuppressWarnings("unchecked")
  private Stream<String> keys(final Map<String, Object> content, final String key) {
    final var entries = Optional.ofNullable(
            (Map<String, Object>) content.get(key))
        .orElse(Map.of());
    return entries.keySet().stream();
  }

  // TODO: I should collate all table sources that use the same db name into a single OpenApi.Source, rather than one per, this will simplify the
  //  generated endpoints.
  private CodeBlock compileSource(
      @Nonnull final Source source,
      final OperationIndex index,
      final Resolver resolver
  ) {
    return compileTable(source.table(), index, resolver);
  }

  private CodeBlock compileTable(
      @Nonnull final Table table,
      final OperationIndex index,
      final Resolver resolver
  ) {
    return CodeBlock.of(
        "\n\t\t@$T(\n\t\t\timplementation=$T.TABLE,\n\t\t\tdb=$S,\n\t\t\toperations = { \n\t\t\t\t$L\n\t\t\t}\n\t\t)",
        OpenApi.Source.class,
        OpenApi.Implementation.class,
        table.db(),
        generateTableOperations(table, index, resolver)
            .collect(CodeBlock.joining(",\n\t\t\t\t"))
    );
  }

  private Stream<CodeBlock> generateTableOperations(
      @Nonnull final Table table, final OperationIndex index,
      final Resolver resolver
  ) {
    return this.processTable(table, index, resolver)
        .map(descriptor -> CodeBlock.of(
            "@$T( value=$S, action=$T.$L, entity=$S )",
            OpenApi.Operation.class,
            descriptor.operationId(),
            Action.class,
            descriptor.operation(),
            descriptor.entity()
        ));

  }

}
