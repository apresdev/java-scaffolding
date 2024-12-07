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
import dev.apres.scaffolding.message.SimpleMessage;

@SupportedAnnotationTypes("dev.apres.scaffolding.rest.generator.OpenApi")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
public class OpenApiProcessor extends AbstractProcessor {

  @Override
  @SuppressWarnings("PMD.GuardLogStatement")
  public boolean process(final Set<? extends TypeElement> annotations, final RoundEnvironment roundEnv) {
    final ProcessorContext context = new ProcessorContext(processingEnv);
    final OperationProcessor processor = new OperationProcessor(context);

    for (final Element element : roundEnv.getElementsAnnotatedWith(OpenApi.class)) {
      context.info(SimpleMessage.of("OpenApiProcessor - Processing {}", element));
      try {
        processor.process((TypeElement) element);
      } catch (final InvalidArgumentException | ProcessorException e) {
        context.error(e.message());
      }
    }

    return true;
  }

}
