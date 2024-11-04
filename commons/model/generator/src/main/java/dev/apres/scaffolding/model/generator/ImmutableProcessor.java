package dev.apres.scaffolding.model.generator;

import java.lang.annotation.Annotation;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.lang.model.element.Modifier;

import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.CodeBlock;
import org.immutables.value.Value.Auxiliary;
import org.immutables.value.Value.Check;
import org.immutables.value.Value.Default;
import org.immutables.value.Value.Derived;
import org.immutables.value.Value.Immutable;
import org.immutables.value.Value.Lazy;
import org.immutables.value.Value.Redacted;
import org.immutables.value.Value.Style;
import org.immutables.value.Value.Style.BuilderVisibility;
import org.immutables.value.Value.Style.ImplementationVisibility;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.model.annotation.Model.Transient;

// processor to add the annotations needed to generate the Immutables implementation
/* default */ final class ImmutableProcessor implements DelegateTypeProcessor, DelegatePropertyProcessor {

  /* default */ static final ImmutableProcessor INSTANCE = new ImmutableProcessor();

  private ImmutableProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModel modelType) {
    // adds the @Immutable annotation on the model itself
    modelType.builder().addAnnotation(
            AnnotationSpec.builder(Immutable.class)
                .addMember("lazyhash", "$L", modelType.processed().annotation().lazyHash())
                .build()
        )
        .addAnnotation(modelStyle(modelType));
  }

  // adds @Default, @Redacted, @Auxiliary, @Derived, @Lazy on the method as needed
  @Override
  public void process(@Nonnull GeneratedModelMethod property) {
    ProcessedModelProperty processed = property.processed();
    Property annotation = processed.annotation();
    if (annotation != null && !annotation.singular().isBlank()) {
      // update the singular to plural dictionary of the model based on the singular form declared on each property
      property.parent().addPluralDictionary(annotation.singular(), processed.name());
    }

    // adds @Derived or @Lazy based on the property
    valueAnnotation(processed.type()).ifPresent(a -> property.builder().addAnnotation(a));

    // for properties providing a default value, add @Default, unless it's a computed value already marked with @Derived or @Lazy
    if (processed.method().getModifiers().contains(Modifier.DEFAULT) && !processed.type().computed()) {
      if (property.check()) {
        GeneratedModel parent = property.parent();
        property.builder().addAnnotation(Check.class)
            .returns(property.parent().name())
            // CHECKSTYLE.OFF: Indentation
            .addStatement(
                "return ($T) $T.super.$L()",
                parent.name(),
                parent.context().types().erasure(parent.processed().type().asType()),
                processed.method().getSimpleName().toString()
            );
        // CHECKSTYLE.ON: Indentation
      } else {
        property.builder().addAnnotation(Default.class);
      }
    }

    // add @Redacted if the property is a secret
    if (processed.secret()) {
      property.builder().addAnnotation(Redacted.class);
    }

    // if the property is marked as transient add @Auxiliary, unless it's already @Lazy, which are always auxiliary
    Transient modelTransient = processed.modelTransient();
    if (modelTransient != null && processed.type() != PropertyType.LAZY) {
      property.builder().addAnnotation(Auxiliary.class);
    }
  }

  private Optional<Class<? extends Annotation>> valueAnnotation(PropertyType type) {
    return switch (type) {
      case STANDARD -> Optional.empty();
      case COMPUTED -> Optional.of(Derived.class);
      case LAZY -> Optional.of(Lazy.class);
      default -> throw new UnsupportedBranchException(SimpleMessage.of("Unsupported model property type: {}", type));
    };
  }

  private AnnotationSpec modelStyle(GeneratedModel generatedModel) {
    ProcessedType<Model> model = generatedModel.processed();
    String visibility = model.annotation().visibility().toString();
    return AnnotationSpec.builder(Style.class)
        .addMember("get", "$L", "{}")
        .addMember("set", "$S", "with*")
        .addMember("typeAbstract", "$S", "_*_Model")
        .addMember("typeImmutable", "$S", "_*")
        .addMember("passAnnotations", JavaPoet.arrayInitializer(Stream.of(Nullable.class, Nonnull.class), v -> CodeBlock.of("$T.class", v)))
        .addMember("visibility", "$T.$L", ImplementationVisibility.class, ImplementationVisibility.valueOf(visibility))
        .addMember("builderVisibility", "$T.$L", BuilderVisibility.class, BuilderVisibility.valueOf(visibility))
        .addMember("depluralize", "$L", "true")
        .addMember("depluralizeDictionary", JavaPoet.arrayInitializer(generatedModel.pluralDictionary().stream()))
        .addMember("redactedMask", "$S", model.annotation().secretMask())
        .build();
  }

}
