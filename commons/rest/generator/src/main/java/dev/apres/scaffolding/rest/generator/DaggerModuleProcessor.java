package dev.apres.scaffolding.rest.generator;

import java.util.stream.Stream;
import javax.annotation.processing.Generated;
import javax.lang.model.element.Modifier;

import com.google.common.base.CaseFormat;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.TypeSpec.Builder;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;
import io.javalin.router.Endpoint.Companion.EndpointBuilder;

import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.Messages;

// generates a Dagger module binding the endpoint's path to its implementation
public class DaggerModuleProcessor {

  private static final String NAME_PATTERN = "_{}_Module";

  private final ClassName name;
  private final TypeSpec.Builder generated;

  /* default */ DaggerModuleProcessor(final ProcessedType<OpenApi> processedType) {
    super();
    name = JavaPoet.generatedClassFrom(ClassName.get(processedType.type()), NAME_PATTERN);
    generated = TypeSpec.interfaceBuilder(name)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(processedType.name(), ClassName.get(OpenApiProcessor.class)))
        ))
        .addAnnotation(ClassName.get(Module.class));
  }

  public void process(final OpenApi.Operation operation, final String path, final ClassName endpoint, final HandlerType method) {
    generated.addMethod(MethodSpec.methodBuilder(Messages.format(
            "provide{}Endpoint",
            CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_CAMEL, operation.value())
        ))
                            .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                            .addAnnotation(ClassName.get(Provides.class))
                            .addAnnotation(ClassName.get(IntoSet.class))
                            .returns(ClassName.get(Endpoint.class))
                            .addParameter(endpoint, "endpoint")
                            .addStatement(
                                "return new $T($T.$L, $S).handler(endpoint::$L)",
                                ClassName.get(EndpointBuilder.class),
                                ClassName.get(HandlerType.class),
                                method,
                                path,
                                operation.value()
                            )
                            .build());
  }

  /* default */ void addReportEndpoint(final String path, final ClassName endpoint, final String pathParameter) {
    generated.addMethod(MethodSpec.methodBuilder("provideReportEndpoint")
                            .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                            .addAnnotation(ClassName.get(Provides.class))
                            .addAnnotation(ClassName.get(IntoSet.class))
                            .returns(ClassName.get(Endpoint.class))
                            .addParameter(endpoint, "endpoint")
                            .addStatement(
                                "return new $T($T.$L, $S).handler(ctx -> endpoint.report(ctx, $S))",
                                ClassName.get(EndpointBuilder.class),
                                ClassName.get(HandlerType.class),
                                HandlerType.POST,
                                path,
                                pathParameter
                            )
                            .build());
  }

  /* default */ ClassName name() {
    return name;
  }

  /* default */ Builder generated() {
    return generated;
  }

}
