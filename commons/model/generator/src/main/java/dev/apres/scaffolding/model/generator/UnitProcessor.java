package dev.apres.scaffolding.model.generator;

import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.unit.UnitQuantity;

// processor to provide special (de)serialization for UnitQuantity properties
// it generates a custom serializer and deserializer and adds the required Jackson annotations
/* default */ final class UnitProcessor implements DelegatePropertyProcessor {

  /* default */ static final UnitProcessor INSTANCE = new UnitProcessor();

  private UnitProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModelMethod property) {
    if (property.parent().processed().annotation().jacksonIntegration()) {
      ProcessorContext context = property.parent().context();
      Types types = context.types();
      TypeMirror returnType = property.type();
      if (types.isAssignable(types.erasure(returnType), context.getType(UnitQuantity.class))) {
        Function<TypeName, MethodSpec> deserializeMethod = this::deserialize;
        SerdeProcessor.createDeserializer(property, deserializeMethod);

        Function<TypeName, MethodSpec> serializeMethod = this::serialize;
        SerdeProcessor.createSerializer(property, serializeMethod);
      }
    }
  }

  private MethodSpec deserialize(TypeName deserializedType) {
    TypeName unit = ((ParameterizedTypeName) deserializedType).typeArguments.get(0);
    CodeBlock code = CodeBlock.builder()
        .beginControlFlow("if (parser.isExpectedStartObjectToken())")
        .addStatement("var type = context.getTypeFactory().constructParametricType($T.class, $T.class)", UnitQuantity.class, unit)
        .addStatement("return context.readValue(parser, type)")
        .endControlFlow()
        .addStatement("return $T.parse(parser.getText(), $T.class)", UnitQuantity.class, unit)
        .build();
    return SerdeProcessor.createDeserializeMethod(deserializedType, code);
  }

  private MethodSpec serialize(TypeName deserializedType) {
    return SerdeProcessor.createSerializeMethod(deserializedType, CodeBlock.of("jsonGenerator.writeString(value.toString());"));
  }

}
