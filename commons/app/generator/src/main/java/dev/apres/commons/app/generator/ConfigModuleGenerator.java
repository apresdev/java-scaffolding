package dev.apres.scaffolding.app.generator;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import javax.inject.Qualifier;
import javax.inject.Singleton;
import javax.lang.model.AnnotatedConstruct;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementVisitor;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;

import com.google.common.collect.ImmutableList;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.WildcardTypeName;
import dagger.Module;
import dagger.Provides;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.config.manager.ConfigManager;
import dev.apres.scaffolding.generator.annotproc.BaseElementVisitor;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;

/* default */ final class ConfigModuleGenerator {

  private static final String CONFIG_NAME_PATTERN = "_{}_Module";

  private ConfigModuleGenerator() {
    throw new AssertionError();
  }

  /* default */ static void generate(ProcessorContext context, ClassName config) {
    ClassName generated = configModule(config);
    TypeSpec.Builder configModule = TypeSpec.interfaceBuilder(generated)
        .addAnnotation(Module.class)
        .addMethod(provideConfig("AppConfigClass")
                       .returns(ParameterizedTypeName.get(ClassName.get(Class.class), WildcardTypeName.subtypeOf(AppConfig.class)))
                       .addStatement("return $T.class", config)
                       .build())
        .addMethod(provideConfig(config.simpleName())
                       .addParameter(TypeName.get(ConfigManager.class), "configManager")
                       .returns(config)
                       .addStatement("return configManager.config()")
                       .build());

    TypeElement type = context.getTypeElement(config.canonicalName());
    visit(new ConfigVisitorContext(context, config), configModule, new ConfigVisitor(), type);

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, configModule, generated, config);
  }

  /* default */ static ClassName configModule(ClassName config) {
    return JavaPoet.generatedClassFrom(config, CONFIG_NAME_PATTERN);
  }

  private static void visit(
      ConfigVisitorContext context,
      TypeSpec.Builder configModule,
      ElementVisitor<Optional<ExecutableElement>, ? super ConfigVisitorContext> visitor,
      TypeElement config
  ) {
    for (Element element : config.getEnclosedElements()) {
      Optional<ExecutableElement> nested = element.accept(visitor, context);
      nested.ifPresent(executableElement -> processConfig(context, configModule, visitor, executableElement));
    }
    for (TypeMirror superConfig : config.getInterfaces()) {
      if (!context.processorContext().types().isSameType(superConfig, context.processorContext().getType(AppConfig.class))) {
        visit(context, configModule, visitor, (TypeElement) context.processorContext().types().asElement(superConfig));
      }
    }
  }

  private static void processConfig(
      ConfigVisitorContext context,
      TypeSpec.Builder configModule,
      ElementVisitor<Optional<ExecutableElement>, ? super ConfigVisitorContext> visitor,
      ExecutableElement method
  ) {
    TypeMirror type = method.getReturnType();
    Element typeAsElement = context.processorContext().types().asElement(type);
    // if the type is not a TypeElement, then it's a variable type from a parameterized config, which may becomes tricky to properly inject,
    // so just skip those
    if (typeAsElement instanceof TypeElement typeElement) {
      ClassName configClass = ClassName.get(typeElement);
      if (context.isNotRecursive(configClass) && context.isNotAlreadyDeclared(method)) {
        List<DeclaredType> qualifiers = qualifiers(context.processorContext(), method);
        provideNestedConfig(configModule, method, context, qualifiers);
        context.add(configClass, qualifiers);
        visit(
            context,
            configModule,
            visitor,
            (TypeElement) context.processorContext().types().asElement(type)
        );
        context.pop();
      }
    }
  }

  private static MethodSpec.Builder provideConfig(String name) {
    return MethodSpec.methodBuilder("provide" + name)
        .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
        .addAnnotation(Provides.class)
        .addAnnotation(Singleton.class);
  }

  private static MethodSpec.Builder provideConfig(ConfigVisitorContext context, ExecutableElement element, String name, String property) {
    return provideConfig(name)
        .returns(TypeName.get(element.getReturnType()))
        .addParameter(context.currentType(), "config")
        .addStatement("return config.$L()", property);
  }

  private static void provideNestedConfig(
      TypeSpec.Builder configModule,
      ExecutableElement element,
      ConfigVisitorContext context,
      Collection<? extends DeclaredType> qualifiers
  ) {
    String property = element.getSimpleName().toString();
    if (qualifiers.isEmpty()) {
      configModule.addMethod(provideConfig(context, element, context.providerNameFor(property, element.getReturnType()), property).build());
    }
    boolean oneQualifier = qualifiers.size() == 1;
    for (DeclaredType qualifier : qualifiers) {
      String name = oneQualifier
                    ? context.providerNameFor(property, element.getReturnType())
                    : context.providerNameFor(property, element.getReturnType(), qualifier);
      configModule.addMethod(provideConfig(context, element, name, property)
                                 .addAnnotation(ClassName.get((TypeElement) qualifier.asElement()))
                                 .build());
    }
  }

  private static List<DeclaredType> qualifiers(ProcessorContext context, AnnotatedConstruct element) {
    ImmutableList.Builder<DeclaredType> qualifiers = ImmutableList.builder();
    for (AnnotationMirror annotation : element.getAnnotationMirrors()) {
      DeclaredType declaredType = annotation.getAnnotationType();
      for (AnnotationMirror metaAnnotation : declaredType.asElement().getAnnotationMirrors()) {
        if (context.types().isAssignable(metaAnnotation.getAnnotationType(), context.getType(Qualifier.class))) {
          qualifiers.add(declaredType);
        }
      }
    }
    return qualifiers.build();
  }

  private static class ConfigVisitor extends BaseElementVisitor<ExecutableElement, ConfigVisitorContext> {

    /* default */ ConfigVisitor() {
      super(true);
    }

    @Override
    public Optional<ExecutableElement> visitExecutable(ExecutableElement e, ConfigVisitorContext context) {
      if (context.processorContext().types().isAssignable(e.getReturnType(), context.processorContext().getType(Config.class))) {
        return Optional.of(e);
      }
      return Optional.empty();
    }

  }

}
