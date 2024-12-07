package dev.apres.scaffolding.model.generator;

import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;

import com.google.auto.service.AutoService;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;

/**
 * Annotation processor generating model implementations for classes annotated with {@link Model}.
 */
@SupportedAnnotationTypes("dev.apres.scaffolding.model.annotation.Model")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
@SuppressWarnings("PMD.GuardLogStatement")
public class ModelProcessor extends AbstractProcessor {

  @Override
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);
    for (Element element : roundEnv.getElementsAnnotatedWith(Model.class)) {
      context.info(SimpleMessage.of("ModelProcessor - Processing {}", element));
      // @Model can only be applied to types
      TypeElement type = (TypeElement) element;
      if (type.getKind() != ElementKind.INTERFACE) {
        context.error(SimpleMessage.of("Model objects must be declared as an interface, can't process: {}", type));
        continue;
      }

      ProcessedType<Model> processed = new ProcessedType<>(type, Model.class);
      GeneratedModel generated = new GeneratedModel(context, processed);
      generated.process();
      generated.write();

      // todo generate JSON Schema?
    }
    return true;
  }

}
