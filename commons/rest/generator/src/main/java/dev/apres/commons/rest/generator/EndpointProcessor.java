package dev.apres.scaffolding.rest.generator;

import java.util.List;
import java.util.stream.Stream;
import javax.annotation.processing.Generated;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.lang.model.element.Modifier;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeSpec;
import io.javalin.http.Context;
import io.swagger.v3.oas.models.parameters.Parameter;

import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.rest.javalin.data.EndpointParameter;
import dev.apres.scaffolding.rest.javalin.data.EndpointParameter.ParameterType;
import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint;
import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint.Type;
import dev.apres.scaffolding.util.Resources;

// generates an implementation of QueryEndpoint reading queries to execute from the configured YAML file
/* default */ class EndpointProcessor {

  private static final String NAME_PATTERN = "_{}_Endpoint";

  private final ClassName name;
  private final TypeSpec.Builder generated;

  /* default */ EndpointProcessor(ProcessedType<OpenApi> processedType) {
    super();
    name = JavaPoet.generatedClassFrom(ClassName.get(processedType.type()), NAME_PATTERN);
    generated = TypeSpec.classBuilder(name)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(processedType.name(), ClassName.get(OpenApiProcessor.class)))
        ))
        .addAnnotation(Singleton.class)
        .superclass(ClassName.get(QueryEndpoint.class))
        .addMethod(MethodSpec.constructorBuilder()
                       .addAnnotation(Inject.class)
                       .addStatement("super()")
                       .build())
        .addMethod(MethodSpec.methodBuilder("queries")
                       .addModifiers(Modifier.PROTECTED)
                       .addAnnotation(Override.class)
                       .returns(ClassName.get(InputStreamSupplier.class))
                       .addStatement("return $T.from($T.find($S).get())", IoSuppliers.class, Resources.class, processedType.annotation().queries())
                       .build());
  }

  // generates a method for each endpoint to implement, delegating to the parent class providing the operation ID and schema
  /* default */ void process(String operation, ClassName schemaModel, Type type, Iterable<? extends Parameter> parameters) {
    CodeBlock.Builder endpointParameters = CodeBlock.builder()
        .add("$T.of(", List.class);
    boolean notFirst = false;
    for (Parameter parameter : parameters) {
      ParameterType parameterType = parameterType(parameter);
      CodeBlock value = JsonSchemaToJava.convert(operation, parameter);
      if (notFirst) {
        endpointParameters.add(",");
      }
      endpointParameters.add("\n  new $T($T.$L, $S, $L, $L)",
                             EndpointParameter.class,
                             ParameterType.class, parameterType,
                             parameter.getName(),
                             value,
                             parameter.getRequired());
      notFirst = true;
    }
    endpointParameters.add("\n)");
    generated.addMethod(MethodSpec.methodBuilder(operation)
                            .addParameter(ClassName.get(Context.class), "context")
                            .addStatement("execute(context, $S, $T.$L, $L, $T_SqlRecordBuilder::buildByName)",
                                          operation, Type.class, type, endpointParameters.build(), schemaModel
                            )
                            .build());
  }

  /* default */ ClassName name() {
    return name;
  }

  /* default */ TypeSpec.Builder generated() {
    return generated;
  }

  private ParameterType parameterType(Parameter parameter) {
    return switch (parameter.getIn()) {
      case "path" -> ParameterType.PATH;
      case "header" -> ParameterType.HEADER;
      case "cookie" -> ParameterType.COOKIE;
      default -> ParameterType.QUERY;
    };
  }

}
