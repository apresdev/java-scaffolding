package dev.apres.scaffolding.rest.generator;

import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;

import com.google.auto.service.AutoService;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.annotproc.ProcessorException;

@SupportedAnnotationTypes("dev.apres.scaffolding.rest.generator.OpenApi")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
public class OpenApiProcessor extends AbstractProcessor {

  @Override
  @SuppressWarnings("PMD.GuardLogStatement")
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);
    OperationProcessor processor = new OperationProcessor(context);

    for (Element element : roundEnv.getElementsAnnotatedWith(OpenApi.class)) {
      try {
        processor.process((TypeElement) element);
      } catch (InvalidArgumentException | ProcessorException e) {
        context.error(e.message());
      }
    }

    return true;
  }

}
