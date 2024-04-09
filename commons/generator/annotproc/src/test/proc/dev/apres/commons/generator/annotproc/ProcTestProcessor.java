package dev.apres.scaffolding.generator.annotproc;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.TypeElement;

import com.google.common.collect.Lists;

@SupportedAnnotationTypes("dev.apres.scaffolding.generator.annotproc.ProcTestAnnot")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public class ProcTestProcessor extends AbstractProcessor {

  /* default */ static final List<Consumer<ProcessorContext>> TESTS = Lists.newArrayList();

  @Override
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);
    for (Consumer<ProcessorContext> test : TESTS) {
      test.accept(context);
    }
    return true;
  }

}
