package dev.apres.scaffolding.rest.generator.test;

import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.MirroredTypesException;
import javax.lang.model.type.TypeMirror;

import com.google.auto.service.AutoService;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMultimap;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.DaggerGeneratorComponent;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.test.cases._TestGeneratorContext;

@SupportedAnnotationTypes("dev.apres.scaffolding.rest.generator.test.OpenApiTest")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
public class OpenApiTestProcessor extends AbstractProcessor {

  @Override
  @SuppressWarnings("PMD.GuardLogStatement")
  public boolean process(final Set<? extends TypeElement> annotations, final RoundEnvironment roundEnv) {

    final var context = new ProcessorContext(processingEnv);

    // Find and process all elements that are annotated with @OpenApiTest
    for (final var openApiTestElement : roundEnv.getElementsAnnotatedWith(OpenApiTest.class)) {
      context.info(SimpleMessage.of("OpenApiTestProcessor - Processing {}", openApiTestElement));
      processOpenApiTest(context, openApiTestElement);
    }

    return true;
  }

  /**
   * Returns the list of {@link TypeMirror} that represent the contents of the {@link OpenApiTest#value()}.
   *
   * @param openApiTest the {@link OpenApiTest} annotation to process.
   * @return the list of {@link TypeMirror} that represent the contents of the {@link OpenApiTest#value()}.
   */
  @Nonnull
  @VisibleForTesting
  List<? extends TypeMirror> typeMirrors(@Nonnull final OpenApiTest openApiTest) {
    List<? extends TypeMirror> result = List.of();
    try {
      //noinspection ResultOfMethodCallIgnored
      openApiTest.value();
    } catch (final MirroredTypesException e) {
      result = e.getTypeMirrors();
    }
    return result;
  }

  /**
   * Processes the {@link Element} containing the {@link OpenApiTest} annotation.
   *
   * @param openApiTestElement the {@link Element} containing the {@link OpenApiTest} annotation
   */
  private void processOpenApiTest(
      @Nonnull final ProcessorContext context,
      @Nonnull final Element openApiTestElement
  ) {
    final var processedType = new ProcessedType<>((TypeElement) openApiTestElement, OpenApiTest.class);

    // Find and process all elements that are included in the @OpenApiTest values()
    for (final var typeMirror : typeMirrors(processedType.annotation())) {
      processOpenApi(context, openApiTestElement, processingEnv.getTypeUtils().asElement(typeMirror));
    }
  }

  /**
   * Processes the {@link Element} containing the {@link OpenApi} annotation.
   *
   * @param openApiTestElement the {@link Element} containing the {@link OpenApiTest} annotation.
   * @param openApiElement the {@link Element} containing the {@link OpenApi} annotation.
   */
  private void processOpenApi(
      @Nonnull final ProcessorContext context,
      @Nonnull final Element openApiTestElement,
      @Nonnull final Element openApiElement

  ) {
    final var processedType = new ProcessedType<>((TypeElement) openApiElement, OpenApi.class);
    final var openApi = processedType.annotation();

    final var specFile = context.projectPath().resolve(openApi.spec()).toAbsolutePath().toFile();
    final var generatorComponent = DaggerGeneratorComponent.builder().build();
    generatorComponent.fullyResolvedApi().configure(specFile);
    generatorComponent.unresolvedApi().configure(specFile);

    // Index the operations...
    final ImmutableMultimap.Builder<String, OpenApi.Operation> indexBuilder = ImmutableMultimap.builder();
    for (final var source : openApi.sources()) {
      for (final var operation : source.operations()) {
        indexBuilder.put(operation.entity(), operation);
      }
    }

    // Generate the test cases.
    generatorComponent.integrationTests().generate(
        _TestGeneratorContext.builder()
            .processorContext(context)
            .className(openApiTestElement.getSimpleName().toString())
            .packageName(processedType.name().packageName())
            .index(indexBuilder.build())
            .build()
    );

  }

}
