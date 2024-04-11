package dev.apres.scaffolding.rest.generator;

import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Generated;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.inject.Singleton;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;

import com.google.auto.service.AutoService;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.TypeSpec;
import dagger.Component;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.annotproc.ProcessorException;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.rest.generator.OpenApi.Implementation;
import dev.apres.scaffolding.rest.generator.OpenApi.Operation;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;

// generates a class with the @OpenApi annotation listing the operations to be generated based on the operations listed in the specification file
// defined by the @DataOperations annotation.
@SupportedAnnotationTypes("dev.apres.scaffolding.rest.generator.DataOperations")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
@SuppressWarnings("PMD.ExcessiveImports")
public class DataOperationsProcessor extends AbstractProcessor {

  private static final Serde YAML = DaggerDataOperationsProcessor_YamlComponent.create().serde();
  private static final String OPERATIONS_KEY = "operations";

  private static final String NAME_PATTERN = "_{}_DataOperations";

  @Override
  @SuppressWarnings("PMD.GuardLogStatement")
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);
    for (Element element : roundEnv.getElementsAnnotatedWith(DataOperations.class)) {
      try {
        process(context, (TypeElement) element);
      } catch (InvalidArgumentException | ProcessorException e) {
        context.error(e.message());
      }
    }

    return true;
  }

  private void process(ProcessorContext context, TypeElement type) {
    ProcessedType<DataOperations> processedType = new ProcessedType<>(type, DataOperations.class);
    DataOperations annotation = processedType.annotation();
    String operations = annotation.operations();

    String operationsResource = context.copyToResource(type, operations);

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
    ClassName name = JavaPoet.generatedClassFrom(ClassName.get(type), NAME_PATTERN);
    TypeSpec.Builder generated = TypeSpec.interfaceBuilder(name)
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
                               operations(context.projectPath().resolve(operations)),
                               operation -> CodeBlock.of("\n  @$T($S)", Operation.class, operation)
                           ))
                           .build());
    JavaPoet.writeGenerated(context.filer(), context::info, context::error, generated, name, processedType);
  }

  @SuppressWarnings({ "unchecked", "PMD.UseConcurrentHashMap" })
  private Stream<String> operations(Path operationsPath) {
    // reads the operations yaml file to list the operations to implement
    Map<String, Object> content = YAML.deserialize(new StreamSerializedInput(IoSuppliers.input(operationsPath)));
    Map<String, Object> operations = (Map<String, Object>) content.get(OPERATIONS_KEY);
    return operations.keySet().stream();
  }

  @Component(
      modules = {
          DefaultJacksonModule.class,
          YamlModule.class,
          DatesModule.class
      }
  )
  @Singleton
      /* default */ interface YamlComponent {

    @Yaml
    Serde serde();

  }

}
