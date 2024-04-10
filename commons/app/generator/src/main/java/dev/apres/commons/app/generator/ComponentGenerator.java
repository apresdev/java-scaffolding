package dev.apres.scaffolding.app.generator;

import java.util.Optional;
import javax.inject.Singleton;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;

import com.google.common.collect.ImmutableList;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import dagger.Component;
import dagger.Module;

import dev.apres.scaffolding.app.bootstrap.App;
import dev.apres.scaffolding.app.bootstrap.App.Builder;
import dev.apres.scaffolding.app.bootstrap.BootstrapComponent;
import dev.apres.scaffolding.app.bootstrap.BootstrapModule;
import dev.apres.scaffolding.generator.annotproc.AnnotationClassArrayValue;
import dev.apres.scaffolding.generator.annotproc.AnnotationClassValue;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/* default */ final class ComponentGenerator {

  private static final String APP_NAME_PATTERN = "_{}_App";
  private static final String BUILDER_NAME_PATTERN = "_{}_Builder";
  private static final String MODULES = "modules";
  private static final String CONFIG = "config";

  private ComponentGenerator() {
    throw new AssertionError();
  }

  // generates a dagger Component that implements the processed interface
  /* default */ static Optional<ClassName> generate(ProcessorContext context, ProcessedType<App> processed) {
    ImmutableList.Builder<TypeName> modules = ImmutableList.<TypeName>builder()
        .add(ClassName.get(BootstrapModule.class));

    ClassName configClass = null;

    Optional<AnnotationMirror> appMirror = context.findAnnotation(processed.type(), App.class);
    Check.that(appMirror.isPresent())
        .otherwise(() -> SimpleMessage.of("Can't find App annotation on {}", processed));
    Optional<TypeMirror> config = context.annotationValue(appMirror.get(), CONFIG, AnnotationClassValue.INSTANCE);
    if (config.isPresent()) {
      configClass = ClassName.get(context.getTypeElement(config.get().toString()));
      // if there is a config, add the Dagger module that will be generated to make the config available to the Dagger graph
      modules.add(ConfigModuleGenerator.configModule(configClass));
    }

    // get the modules listed
    context.annotationValue(appMirror.get(), MODULES, AnnotationClassArrayValue.INSTANCE)
        .ifPresent(classes -> {
          classes.forEach(module -> modules.add(assertModule(context, module)));
        });

    ClassName generated = JavaPoet.generatedClassFrom(processed.name(), APP_NAME_PATTERN);
    TypeSpec.Builder app = TypeSpec.interfaceBuilder(generated)
        .addSuperinterface(processed.name())
        .addSuperinterface(TypeName.get(BootstrapComponent.class))
        .addAnnotation(Singleton.class)
        .addAnnotation(AnnotationSpec.builder(Component.class)
                           .addMember(MODULES, JavaPoet.arrayInitializer(
                               modules.build().stream(),
                               module -> CodeBlock.of("$T.class", module)
                           ))
                           .build());
    for (Modifier modifier : processed.type().getModifiers()) {
      if (modifier == Modifier.PUBLIC) {
        app.addModifiers(Modifier.PUBLIC);
      }
    }

    builder(processed).ifPresent(app::addType);

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, app, generated, processed);

    return Optional.ofNullable(configClass);
  }

  private static TypeName assertModule(ProcessorContext context, TypeMirror module) {
    Check.that(context.findAnnotation((TypeElement) context.types().asElement(module), Module.class).isPresent())
        .otherwise(() -> SimpleMessage.of("{} is not annotated with dagger.Module", module));
    return TypeName.get(module);
  }

  private static Optional<TypeSpec> builder(ProcessedType<App> processed) {
    for (Element enclosedElement : processed.type().getEnclosedElements()) {
      if (enclosedElement instanceof TypeElement typeElement && typeElement.getAnnotationsByType(Builder.class).length > 0) {
        ClassName builderName = ClassName.get(typeElement);
        return Optional.of(TypeSpec.interfaceBuilder(JavaPoet.generatedClassFrom(builderName, BUILDER_NAME_PATTERN))
                               .addSuperinterface(builderName)
                               .addAnnotation(Component.Builder.class)
                               .addModifiers(Modifier.PUBLIC)
                               .addModifiers(Modifier.STATIC)
                               .build());
      }
    }
    return Optional.empty();
  }

}
