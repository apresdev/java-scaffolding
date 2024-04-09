package dev.apres.scaffolding.model.generator;

import java.io.IOException;
import java.util.function.Function;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.TypeSpec.Builder;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.message.Messages;

// utility for processors generating a Jackson serializer or deserializer
/* default */ final class SerdeProcessor {

  // Jackson is not in the classpath of the annotation processor, we need to reference those by their fully qualified name
  // the Jackson processor will already complain if Jackson is not in the classpath, so no need to check here
  private static final ClassName JSON_DESERIALIZE = ClassName.bestGuess("com.fasterxml.jackson.databind.annotation.JsonDeserialize");
  private static final ClassName JSON_DESERIALIZER = ClassName.bestGuess("com.fasterxml.jackson.databind.JsonDeserializer");
  private static final ClassName JSON_PARSER = ClassName.bestGuess("com.fasterxml.jackson.core.JsonParser");
  private static final ClassName DESERIALIZATION_CONTEXT = ClassName.bestGuess("com.fasterxml.jackson.databind.DeserializationContext");
  private static final ClassName JSON_SERIALIZE = ClassName.bestGuess("com.fasterxml.jackson.databind.annotation.JsonSerialize");
  private static final ClassName JSON_SERIALIZER = ClassName.bestGuess("com.fasterxml.jackson.databind.JsonSerializer");
  private static final ClassName JSON_GENERATOR = ClassName.bestGuess("com.fasterxml.jackson.core.JsonGenerator");
  private static final ClassName SERIALIZER_PROVIDER = ClassName.bestGuess("com.fasterxml.jackson.databind.SerializerProvider");
  private static final String DESERIALIZER_NAME_PATTERN = "_{}_{}_Deserializer";
  private static final String SERIALIZER_NAME_PATTERN = "_{}_{}_Serializer";

  private SerdeProcessor() {
    throw new AssertionError();
  }

  // creates the deserializer class extending JsonDeserializer<PropertyType>
  /* default */ static void createDeserializer(
      GeneratedModelMethod property,
      Function<? super TypeName, MethodSpec> deserializer
  ) {
    createJacksonSerde(property, deserializer, DESERIALIZER_NAME_PATTERN, JSON_DESERIALIZER, JSON_DESERIALIZE);
  }

  // creates the PropertyType deserialize(JsonParser parser, DeserializationContext context) method
  /* default */ static MethodSpec createDeserializeMethod(TypeName deserializedType, CodeBlock codeBlock) {
    return MethodSpec.methodBuilder("deserialize")
        .addModifiers(Modifier.PUBLIC)
        .addAnnotation(Override.class)
        .addAnnotation(JavaPoet.suppressUnchecked())
        .returns(deserializedType)
        .addParameter(JSON_PARSER, "parser")
        .addParameter(DESERIALIZATION_CONTEXT, "context")
        .addException(ClassName.get(IOException.class))
        .addCode(codeBlock)
        .build();
  }

  // creates the serializer class extending JsonSerializer<PropertyType>
  /* default */ static void createSerializer(
      GeneratedModelMethod property,
      Function<? super TypeName, MethodSpec> serializer
  ) {
    createJacksonSerde(property, serializer, SERIALIZER_NAME_PATTERN, JSON_SERIALIZER, JSON_SERIALIZE);
  }

  // creates the void serialize(PropertyType value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) method
  /* default */ static MethodSpec createSerializeMethod(TypeName serializedType, CodeBlock codeBlock) {
    return MethodSpec.methodBuilder("serialize")
        .addModifiers(Modifier.PUBLIC)
        .addAnnotation(Override.class)
        .returns(void.class)
        .addParameter(serializedType, "value")
        .addParameter(JSON_GENERATOR, "jsonGenerator")
        .addParameter(SERIALIZER_PROVIDER, "serializerProvider")
        .addException(ClassName.get(IOException.class))
        .addCode(codeBlock)
        .build();
  }

  private static void createJacksonSerde(
      GeneratedModelMethod property,
      Function<? super TypeName, MethodSpec> code,
      String namePattern,
      ClassName baseClass,
      ClassName annotation
  ) {
    ClassName name = JavaPoet.generatedClassFrom(
        property.parent().processed().name(),
        processedName -> Messages.format(namePattern, processedName, property.processed().name())
    );
    ProcessorContext context = property.parent().context();
    TypeMirror type = property.type();
    TypeName deserializedType = deserializedType(property, context, type);
    TypeName superType = ParameterizedTypeName.get(baseClass, deserializedType);
    Builder builder = TypeSpec.classBuilder(name)
        .superclass(superType)
        .addAnnotation(GeneratedProcessor.INSTANCE.generated(property.processed().toString()))
        .addMethod(code.apply(deserializedType));

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, builder, name, property.processed());

    // add the JsonSerialize/Deserialize(using = ...) on the property
    property.builder().addAnnotation(JavaPoet.annotation(annotation, CodeBlock.of("using = $T.class", name)));
  }

  // figures out the type of the deserialized object, dealing with type parameters and variable types
  private static TypeName deserializedType(GeneratedModelMethod property, ProcessorContext context, TypeMirror type) {
    if (type instanceof DeclaredType declaredType && !declaredType.getTypeArguments().isEmpty()) {
      // for parameterized types, starts with the raw class
      ClassName rawType = ClassName.get((TypeElement) context.types().asElement(context.types().erasure(declaredType)));
      // then build a new parameterized type with the processed type parameters
      // the parameter type could be variable types like T, for which we need to resolve what it actually refers to
      return ParameterizedTypeName.get(rawType, typeParameters(property, context, declaredType));
    }
    return TypeName.get(type);
  }

  // figures out the actual type of a type parameter
  private static TypeName[] typeParameters(GeneratedModelMethod property, ProcessorContext context, DeclaredType type) {
    TypeName[] parameters = new TypeName[type.getTypeArguments().size()];
    for (int i = 0; i < parameters.length; i++) {
      TypeMirror parameterType = property.parameterizedTypes().resolve(type.getTypeArguments().get(i));
      if (parameterType instanceof TypeVariable variable) {
        // if it's a variable type (T), build a type for the bound of the variable (T extends MyType)
        parameters[i] = deserializedType(property, context, variable.getUpperBound());
      } else {
        // otherwise use the type as-is
        parameters[i] = deserializedType(property, context, parameterType);
      }
    }
    return parameters;
  }

}
