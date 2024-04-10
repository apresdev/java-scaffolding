package dev.apres.scaffolding.app.generator;

import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Name;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import org.apache.commons.lang3.StringUtils;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Loop;

/* default */ class ConfigVisitorContext {

  private final ProcessorContext processorContext;
  private final Deque<ClassName> parents = Lists.newLinkedList();
  private final Set<ClassName> providedWithoutQualifier = Sets.newHashSet();
  private final Set<ExecutableElement> declared = Sets.newHashSet();

  /* default */ ConfigVisitorContext(ProcessorContext context, ClassName appConfig) {
    super();
    this.processorContext = context;
    parents.add(appConfig);
    providedWithoutQualifier.add(appConfig);
  }

  /* default */ ProcessorContext processorContext() {
    return processorContext;
  }

  /* default */ boolean isNotRecursive(ClassName config) {
    return !parents.contains(config);
  }

  /* default */ boolean isNotAlreadyDeclared(ExecutableElement method) {
    return declared.add(method);
  }

  /* default */ String providerNameFor(String property, TypeMirror type) {
    return Messages.format("{}{}{}", parentName(), capitalize(property), type(type));
  }

  /* default */ String providerNameFor(String property, TypeMirror type, DeclaredType qualifier) {
    return Messages.format("{}{}{}{}", parentName(), capitalize(property), qualifier.asElement().getSimpleName(), type(type));
  }

  /* default */ TypeName currentType() {
    return parents.getLast();
  }

  /* default */ void add(ClassName config, Collection<DeclaredType> qualifiers) {
    parents.add(config);
    if (qualifiers.isEmpty()) {
      Check.that(providedWithoutQualifier.add(config))
          .otherwise(() -> SimpleMessage.of("Config type '{}' already provided, add @Qualifier annotations to distinguish them", config));
    }
  }

  /* default */ void pop() {
    parents.removeLast();
  }

  private String parentName() {
    List<String> names = Loop.map(parents, type -> capitalize(type.simpleName()));
    return Joiner.on("").join(names);
  }

  private String capitalize(String name) {
    return StringUtils.capitalize(name);
  }

  private Name type(TypeMirror type) {
    return processorContext.types().asElement(type).getSimpleName();
  }

}
