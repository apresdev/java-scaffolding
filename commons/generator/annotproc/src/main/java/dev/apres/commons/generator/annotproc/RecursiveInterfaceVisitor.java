package dev.apres.scaffolding.generator.annotproc;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;

import com.google.common.collect.ImmutableMap;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

public final class RecursiveInterfaceVisitor {

  private RecursiveInterfaceVisitor() {
    throw new AssertionError();
  }

  public static <R, C> void visit(
      C context,
      TypeElement type,
      BaseElementVisitor<R, C> visitor,
      BiConsumer<? super R, Map<String, TypeMirror>> processor
  ) {
    visit(context, type, visitor, Map.of(), processor);
  }

  private static <R, C> void visit(
      C context,
      TypeElement type,
      BaseElementVisitor<R, C> visitor,
      Map<String, TypeMirror> variableTypes,
      BiConsumer<? super R, Map<String, TypeMirror>> processor
  ) {
    for (Element enclosedElement : type.getEnclosedElements()) {
      enclosedElement.accept(visitor, context).ifPresent(property -> processor.accept(property, variableTypes));
    }
    // also visit all interfaces implemented by the type that may contain additional model properties
    for (TypeMirror implementedInterface : type.getInterfaces()) {
      DeclaredType declaredInterface = (DeclaredType) implementedInterface;
      TypeElement implementedElement = (TypeElement) ((DeclaredType) implementedInterface).asElement();
      List<? extends TypeMirror> parameterTypes = declaredInterface.getTypeArguments();
      List<? extends TypeParameterElement> parameters = implementedElement.getTypeParameters();
      int size = parameters.size();
      Check.that(parameterTypes.size() == size)
          .otherwise(() -> SimpleMessage.of("Incompatible type parameters for {}: {} vs {}", implementedInterface, parameterTypes, parameters));
      ImmutableMap.Builder<String, TypeMirror> typeParameters = ImmutableMap.builderWithExpectedSize(variableTypes.size() + size);
      for (int i = 0; i < size; i++) {
        typeParameters.put(parameters.get(i).toString(), resolve(parameterTypes.get(i), variableTypes));
      }
      visit(context, implementedElement, visitor, typeParameters.build(), processor);
    }
  }

  private static TypeMirror resolve(TypeMirror type, Map<String, TypeMirror> variableTypes) {
    if (type instanceof TypeVariable) {
      return variableTypes.getOrDefault(type.toString(), type);
    }
    return type;
  }

}
