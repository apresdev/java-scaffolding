package dev.apres.scaffolding.model.generator;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeName;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.SingletonBehaviour;
import dev.apres.scaffolding.type.TypeWrapper;

// processor to generate a Jackson deserializer able to read either a single value or a list into a list/set model property
/* default */ final class SingularDeserializerProcessor implements DelegatePropertyProcessor {

  private static final ClassName BASE_DESERIALIZER = ClassName
      .bestGuess("dev.apres.scaffolding.serde.jackson.helper.SingletonOrCollectionDeserializer");
  private static final String INDENT = "  ";

  /* default */ static final SingularDeserializerProcessor INSTANCE = new SingularDeserializerProcessor();

  private SingularDeserializerProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModelMethod property) {
    Property annot = property.processed().annotation();
    if (annot != null && annot.type().computed()) {
      // computed values don't need to be deserialized
      return;
    }
    SingletonBehaviour behaviour = behaviour(property.processed().annotation());
    ProcessedType<Model> model = property.parent().processed();
    // if the property allows deserializing singleton values in place of lists, and Jackson integration is enabled on the model
    if (behaviour.allowed() && model.annotation().jacksonIntegration()) {
      ProcessorContext context = property.parent().context();
      TypeMirror type = property.type();
      // check if the return is an iterable
      if (context.isIterableType(type) && type instanceof DeclaredType declaredType) {
        // create the deserializer class
        Function<TypeName, MethodSpec> method = (deserializedType) -> deserialize(property, context, declaredType, deserializedType, behaviour);
        SerdeProcessor.createDeserializer(property, method);
      }
    }
  }

  private SingletonBehaviour behaviour(Property annotation) {
    return annotation == null ? SingletonBehaviour.COMMA_SEPARATED : annotation.singletonBehaviour();
  }

  // implements the deserialize method from JsonDeserializer
  private MethodSpec deserialize(
      GeneratedModelMethod property,
      ProcessorContext context,
      DeclaredType type,
      TypeName deserializedType,
      SingletonBehaviour behaviour
  ) {
    // the type of collection to create (list or set)
    TypeMirror collectionType = context.types().erasure(type);
    // invoke the SingletonOrCollectionDeserializer utility for actual deserialization
    CodeBlock.Builder builder = CodeBlock.builder()
        .add("$T.deserialize(\n", BASE_DESERIALIZER)
        .add("parser,\n")
        .add("context,\n")
        .add("$T.class,\n", collectionType)
        .add(typeWrapper(context, property.parameterizedTypes().resolve(type.getTypeArguments().get(0)), INDENT)).add(",\n")
        .add("$T::of,\n", context.types().isAssignable(collectionType, context.getType(Set.class)) ? Set.class : List.class)
        .add("$L", behaviour == SingletonBehaviour.COMMA_SEPARATED)
        .add(")");
    return SerdeProcessor.createDeserializeMethod(deserializedType, CodeBlock.of("return $L;", builder.build()));
  }

  // creates an instance of TypeWrapper that represents the type to deserialize
  // for parameterized types, because of type erasure, we can't just pass List<String>.class, that just points to List.class at runtime
  // this will loop through the parameterized types, recursively, and create the TypeWrapper needed to tell Jackson what type to actually
  // deserialize into at runtime
  private CodeBlock typeWrapper(ProcessorContext context, TypeMirror type, String indent) {
    TypeMirror typeToBuild;
    if (type instanceof TypeVariable variable) {
      typeToBuild = variable.getUpperBound();
    } else {
      typeToBuild = type;
    }
    TypeMirror rawType = context.types().erasure(typeToBuild);
    CodeBlock.Builder builder = CodeBlock.builder()
        .add("$T.builder($T.class)\n", TypeWrapper.class, rawType);
    if (typeToBuild instanceof DeclaredType declaredType) {
      for (TypeMirror arg : declaredType.getTypeArguments()) {
        builder.add("$L.addParameter($L)\n", indent, typeWrapper(context, arg, indent + INDENT));
      }
    }
    return builder.add("$L.build()", indent).build();
  }

}
