package dev.apres.scaffolding.model.generator;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.lang.model.element.Element;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.TypeSpec.Builder;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.annotproc.RecursiveInterfaceVisitor;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.PluralDictionary;
import dev.apres.scaffolding.util.Check;

// wrapper around a generated class by the processor
@SuppressWarnings("PMD.GuardLogStatement")
/* default */ class GeneratedModel {

  // the processing context provided by the compiler
  private final ProcessorContext context;
  // a reference to the type being processed this class is generated for
  private final ProcessedType<Model> processed;
  // the name of the model object to generate
  private final ClassName name;

  // the builder for the generated Java class
  private final Builder builder;
  // tracks the singular forms collected in the properties
  private final Collection<String> pluralDictionary = Lists.newArrayList();
  // the processors to apply
  private final List<DelegateTypeProcessor> processors;
  // processor for toString, equals and hashCode methods
  private final ObjectMethodProcessor objectMethodProcessor;
  // the list of properties found in the model
  private final List<GeneratedModelMethod> properties = Lists.newArrayList();
  // the name of the hash map property, if any, to hold any unknown properties in the model
  private String anyProperty;

  /* default */ GeneratedModel(@Nonnull ProcessorContext context, @Nonnull ProcessedType<Model> processed) {
    super();
    this.context = context;
    this.processed = processed;
    this.name = JavaPoet.generatedClassFrom(processed.name(), processed.annotation().modelNamePattern());
    // creates a new abstract class for the model object, implementing the processed type
    builder = TypeSpec.classBuilder(name)
        .addModifiers(Modifier.ABSTRACT);

    processors = List.of(
        TypeProcessor.INSTANCE,
        VisibilityProcessor.INSTANCE,
        GeneratedProcessor.INSTANCE,
        ImmutableProcessor.INSTANCE,
        JacksonProcessor.INSTANCE,
        PropertyProcessor.INSTANCE,
        PolymorphicProcessor.INSTANCE
    );
    objectMethodProcessor = new ObjectMethodProcessor(processed);
  }

  /* default */ void process() {
    // navigate the class hierarchy to find all relevant @PluralDictionary annotations
    collectDictionaries(processed.type());
    try {
      // find all model properties and process them
      RecursiveInterfaceVisitor.visit(this, processed.type(), new ModelVisitor(), this::processNewProperty);

      // delegate model type generation to all delegate processors
      // this needs to happen after we've collected properties, as some of the behaviours requires to know what properties are available
      for (DelegateTypeProcessor processor : processors) {
        processor.process(this);
      }
    } catch (InvalidArgumentException e) {
      context.error(e.message());
    }
  }

  /* default */ void write() {
    // check the state of the processor implementing equals, hashCode and toString and log a warning if equals and hashCode are not consistent
    if (!objectMethodProcessor.equalsAndHashCodeConsistent()) {
      context.warn(SimpleMessage.of(
          "equals and hashCode methods should always be overridden together to respect their contract, only one of them is overridden in {}",
          processed
      ));
    }
    // actually writes the generated class
    JavaPoet.writeGenerated(context.filer(), context::info, context::error, builder, name, processed);
  }

  @Nonnull
  /* default */ ClassName name() {
    return name;
  }

  @Nonnull
  /* default */ Builder builder() {
    return builder;
  }

  @Nonnull
  /* default */ ProcessorContext context() {
    return context;
  }

  @Nonnull
  /* default */ ProcessedType<Model> processed() {
    return processed;
  }

  /* default */ void addPluralDictionary(@Nonnull String singular, @Nonnull String plural) {
    pluralDictionary.add(Messages.format("{}:{}", singular, plural));
  }

  @Nonnull
  /* default */ Collection<String> pluralDictionary() {
    return ImmutableSet.copyOf(pluralDictionary);
  }

  @Nonnull
  /* default */ ObjectMethodProcessor objectMethodProcessor() {
    return objectMethodProcessor;
  }

  @Nonnull
  /* default */ List<GeneratedModelMethod> properties() {
    return List.copyOf(properties);
  }

  /* default */ boolean hasProperty(String name) {
    for (GeneratedModelMethod property : properties) {
      if (name.equals(property.processed().javaName())) {
        return true;
      }
    }
    return false;
  }

  // for each property found by the visitor:
  //  - process the property and generate code as needed
  //  - update the list of properties in the model
  //  - check that there is only one property with the 'any' flag
  private void processNewProperty(GeneratedModelMethod property, Map<String, TypeMirror> variableTypes) {
    property.process(variableTypes);
    builder.addMethod(property.build());
    properties.add(property);
    if (property.any()) {
      Check.that(anyProperty == null)
          .otherwise(() -> SimpleMessage.of("Only one property can be marked with any=true: {} and {} marked in {}",
                                            anyProperty, property.processed().name(), processed
          ));
      anyProperty = property.processed().javaName();
    }
  }

  private void collectDictionaries(Element element) {
    // find all annotation on the type
    PluralDictionary[] dictionaries = element.getAnnotationsByType(PluralDictionary.class);
    for (PluralDictionary dictionary : dictionaries) {
      pluralDictionary.addAll(Arrays.asList(dictionary.value()));
    }
    // along with any annotations on the enclosing type (package, or enclosing class for inner classes)
    Element parent = element.getEnclosingElement();
    if (parent != null) {
      collectDictionaries(parent);
    }

    if (element instanceof TypeElement typeElement) {
      // also check for annotations on implemented interfaces
      for (TypeMirror implementedInterface : typeElement.getInterfaces()) {
        collectDictionaries(((DeclaredType) implementedInterface).asElement());
      }
    }
  }

}
