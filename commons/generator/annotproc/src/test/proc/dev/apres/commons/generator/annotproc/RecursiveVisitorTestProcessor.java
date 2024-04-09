package dev.apres.scaffolding.generator.annotproc;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;

import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;

import dev.apres.scaffolding.exception.UnsupportedBranchException;

@SupportedAnnotationTypes("dev.apres.scaffolding.generator.annotproc.ProcTestAnnot")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public class RecursiveVisitorTestProcessor extends AbstractProcessor {

  @Override
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    ProcessorContext context = new ProcessorContext(processingEnv);
    for (Element element : roundEnv.getElementsAnnotatedWith(ProcTestAnnot.class)) {
      TypeSpec.Builder generated = TypeSpec.interfaceBuilder("Generated");
      RecursiveInterfaceVisitor.visit(context, (TypeElement) element, new MethodVisitor(), (returnType, variableTypes) -> {
        ParameterizedTypes parameterizedTypes = new ParameterizedTypes(context, variableTypes);
        generated.addMethod(MethodSpec.methodBuilder("field")
                                .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                                .returns(parameterizedTypes.resolve(TypeName.get(returnType)))
                                .addParameter(parameterizedTypes.buildImmutableType(returnType), "value")
                                .build());
      });
      try {
        JavaFile.builder("test", generated.build()).build().writeTo(context.filer());
      } catch (IOException e) {
        throw new UnsupportedBranchException("error writing generated class", e);
      }
    }
    return true;
  }

  private static class MethodVisitor extends BaseElementVisitor<TypeMirror, ProcessorContext> {

    /* default */ MethodVisitor() {
      super(true);
    }

    @Override
    public Optional<TypeMirror> visitExecutable(ExecutableElement e, ProcessorContext context) {
      return Optional.of(e.getReturnType());
    }

  }

}
