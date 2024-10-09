package dev.apres.scaffolding.app.generator;

import java.util.Collection;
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
import javax.lang.model.type.TypeMirror;

import com.google.auto.service.AutoService;
import com.google.common.collect.Sets;
import com.squareup.javapoet.ClassName;

import dev.apres.scaffolding.app.bootstrap.App;
import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;

@SupportedAnnotationTypes({ "dev.apres.scaffolding.app.bootstrap.App", "dev.apres.scaffolding.app.bootstrap.App.Config" })
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@AutoService(Processor.class)
@SuppressWarnings("PMD.GuardLogStatement")
public class AppProcessor extends AbstractProcessor {

  @Override
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);

    // set to collect all configs annotated with App.Config or listed as the config in the App annotation
    Set<ClassName> configs = Sets.newHashSet();

    try {
      processApp(roundEnv, context, configs);
      collectConfigs(roundEnv, context, configs);

      for (ClassName config : configs) {
        ConfigModuleGenerator.generate(context, config);
      }
    } catch (InvalidArgumentException | UnsupportedBranchException e) {
      context.error(e.getMessage());
    }

    return true;
  }

  private void processApp(RoundEnvironment roundEnv, ProcessorContext context, Collection<? super ClassName> configs) {
    for (Element element : roundEnv.getElementsAnnotatedWith(App.class)) {
      context.info(SimpleMessage.of("AppProcessor - @App - Processing {}", element));
      TypeElement type = (TypeElement) element;
      if (type.getKind() != ElementKind.INTERFACE) {
        context.error(SimpleMessage.of("App components must be declared as an interface, can't process: {}", type));
        continue;
      }
      ComponentGenerator.generate(context, new ProcessedType<>(type, App.class)).ifPresent(configs::add);
    }
  }

  private void collectConfigs(RoundEnvironment roundEnv, ProcessorContext context, Collection<? super ClassName> configs) {
    for (Element element : roundEnv.getElementsAnnotatedWith(App.Config.class)) {
      context.info(SimpleMessage.of("AppProcessor - @Config - Processing {}", element));
      TypeElement type = (TypeElement) element;
      boolean invalid = true;
      if (type.getKind() == ElementKind.INTERFACE) {
        TypeMirror appConfig = context.getType(AppConfig.class);
        for (TypeMirror implemented : type.getInterfaces()) {
          if (context.types().isAssignable(implemented, appConfig)) {
            invalid = false;
          }
        }
      }
      if (invalid) {
        context.error(SimpleMessage.of("App Configs must be declared as an interface extending AppConfig, can't process: {}", type));
        continue;
      }
      configs.add(ClassName.get(type));
    }
  }

}
