package dev.apres.scaffolding.model.generator;

import java.util.Arrays;
import java.util.Optional;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableSet;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;

// processor to add Jackson annotations for proper (de)serialization
/* default */ final class JacksonProcessor implements DelegateTypeProcessor, DelegatePropertyProcessor {

  // Jackson is not in the classpath of the generator, but should be in the classpath of the generated model if Jackson integration is enabled
  // we need to reference annotations by their fully qualified names rather than a reference to the class, since we don't have access to it here
  private static final ClassName JSON_PROPERTY = ClassName.bestGuess("com.fasterxml.jackson.annotation.JsonProperty");
  private static final ClassName JSON_IGNORE = ClassName.bestGuess("com.fasterxml.jackson.annotation.JsonIgnore");
  private static final ClassName JSON_ALIAS = ClassName.bestGuess("com.fasterxml.jackson.annotation.JsonAlias");
  private static final ClassName JSON_ANY_GETTER = ClassName.bestGuess("com.fasterxml.jackson.annotation.JsonAnyGetter");
  private static final ClassName JSON_SERIALIZE = ClassName.bestGuess("com.fasterxml.jackson.databind.annotation.JsonSerialize");
  private static final ClassName JSON_IGNORE_PROPERTIES = ClassName.bestGuess("com.fasterxml.jackson.annotation.JsonIgnoreProperties");
  private static final char SINGULAR_PLURAL_SEPARATOR = ':';

  /* default */ static final JacksonProcessor INSTANCE = new JacksonProcessor();

  private JacksonProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModel modelType) {
    if (apply(modelType)) {
      // for Immutables to generate the right code for deserialization, we need to add @JsonSerialize to the class
      modelType.builder().addAnnotation(JSON_SERIALIZE);

      // add @JsonIgnoreProperties as needed
      Model annotation = modelType.processed().annotation();
      boolean ignoreUnknown = annotation.ignoreUnknown();
      String[] ignore = annotation.ignore();
      if (ignoreUnknown || ignore.length > 0) {
        AnnotationSpec.Builder builder = AnnotationSpec.builder(JSON_IGNORE_PROPERTIES)
            .addMember("ignoreUnknown", "$L", ignoreUnknown);
        if (ignore.length > 0) {
          builder.addMember("value", "$L", JavaPoet.arrayInitializer(Arrays.stream(ignore)));
        }
        modelType.builder().addAnnotation(builder.build());
      }
    }
  }

  @Override
  public void process(@Nonnull GeneratedModelMethod property) {
    if (apply(property.parent())) {
      ProcessedModelProperty processed = property.processed();
      if (processed.type() == PropertyType.STANDARD) {
        processStandardProperty(property, processed);
      } else {
        // ignore computed or lazy properties from serialization
        property.builder().addAnnotation(JSON_IGNORE);
      }
    }
  }

  // checks if the Jackson integration is enabled, and logs a warning if it is but Jackson can't be found in the Classpath
  @SuppressWarnings("PMD.GuardLogStatement")
  private boolean apply(GeneratedModel model) {
    if (model.processed().annotation().jacksonIntegration()) {
      ProcessorContext context = model.context();
      if (context.getTypeElement(JSON_PROPERTY.canonicalName()) == null
          || context.getTypeElement(JSON_SERIALIZE.canonicalName()) == null) {
        context.warn(SimpleMessage.of(
            "Jackson integration is enabled, but Jackson doesn't seem to be in the Classpath, this will likely result in a compilation error"));
      }
      return true;
    }
    return false;
  }

  // adds @JsonProperty, @JsonIgnore, @JsonAlias and @JsonAnyGetter as needed
  private void processStandardProperty(GeneratedModelMethod property, ProcessedModelProperty processed) {
    Property annotation = processed.annotation();
    ImmutableSet.Builder<String> aliases = ImmutableSet.builder();
    boolean notAny = true;
    if (annotation != null) {
      aliases.add(annotation.alias());
      if (annotation.usage() == PropertyUsage.ANY) {
        notAny = false;
        property.builder().addAnnotation(JSON_ANY_GETTER);
      }
    }
    if (notAny) {
      if (processed.isTransient()) {
        property.builder().addAnnotation(JSON_IGNORE);
      } else if (!property.check()) {
        property.builder().addAnnotation(JavaPoet.annotation(JSON_PROPERTY, CodeBlock.of("$S", processed.name())));
      }
    }

    // adds @JsonAlias with the aliases defined, and the singular form defined by the property or in the plural dictionary of the model, if any
    singular(processed.name(), annotation, property.parent()).ifPresent(aliases::add);
    if (!aliases.build().isEmpty()) {
      property.builder().addAnnotation(JavaPoet.annotation(JSON_ALIAS, JavaPoet.arrayInitializer(aliases.build().stream())));
    }
  }

  // finds the singular form for the property, either from the Property annotation itself, or from the plural dictionary defined on the model or
  // its class hierarchy
  private Optional<String> singular(String name, Property annotation, GeneratedModel model) {
    String singular = "";
    if (annotation != null) {
      singular = annotation.singular();
    }
    if (singular.isBlank()) {
      // if the singular form is not defined on the property, check if it exists in the plural dictionary of the model
      // the dictionary is a list of singular:plural strings
      for (String entry : model.pluralDictionary()) {
        int sep = entry.indexOf(SINGULAR_PLURAL_SEPARATOR);
        if (sep > 0) {
          String plural = entry.substring(sep + 1);
          // if the name of the property matches the plural form in the dictionary, use the matching singular form
          if (name.equals(plural)) {
            return Optional.of(entry.substring(0, sep));
          }
        }
      }
    } else {
      return Optional.of(singular);
    }
    return Optional.empty();
  }

}
