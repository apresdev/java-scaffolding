package dev.apres.scaffolding.generator.annotproc;

import java.util.List;
import java.util.Map;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;
import javax.lang.model.util.Types;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeVariableName;
import com.squareup.javapoet.WildcardTypeName;

// utility to deal with parameterized types
// Immutables generates with* method using Iterable<? extends Type> when the property is declared with List<Type>
// this generates the right type to use for the with* method so that it matches immutable
public final class ParameterizedTypes {

  private final Types types;

  private final List<TypeMirror> finalTypes;
  private final ProcessorContext context;
  private final Map<String, TypeMirror> variableTypes;

  public ParameterizedTypes(ProcessorContext context, Map<String, TypeMirror> variableTypes) {
    super();
    this.context = context;
    this.types = context.types();
    this.variableTypes = variableTypes;

    // Immutables doesn't add the wildcard type parameter for those types
    this.finalTypes = List.of(
        context.getType(String.class),
        context.getType(Boolean.class),
        context.getType(Byte.class),
        context.getType(Character.class),
        context.getType(Short.class),
        context.getType(Integer.class),
        context.getType(Long.class),
        context.getType(Float.class),
        context.getType(Double.class)
    );
  }

  public TypeMirror resolve(TypeMirror type) {
    if (type instanceof TypeVariable variable) {
      return variableTypes.getOrDefault(variable.toString(), type);
    }
    return type;
  }

  public TypeName resolve(TypeName type) {
    if (type instanceof TypeVariableName variableType) {
      TypeMirror parameterType = variableTypes.get(variableType.name);
      if (parameterType != null) {
        return resolve(TypeName.get(parameterType));
      }
    }
    if (type instanceof ParameterizedTypeName parameterizedType) {
      TypeName[] arguments = new TypeName[parameterizedType.typeArguments.size()];
      for (int i = 0; i < arguments.length; i++) {
        arguments[i] = resolve(parameterizedType.typeArguments.get(i));
      }
      return ParameterizedTypeName.get(parameterizedType.rawType, arguments);
    }
    return type;
  }

  public TypeName buildImmutableType(TypeMirror type) {
    TypeMirror toBuild = resolve(type);
    // deal with iterables and maps, all other types can be used as-is
    if (context.isIterableType(toBuild) && toBuild instanceof DeclaredType declaredType) {
      return ParameterizedTypeName.get(ClassName.get(Iterable.class), typeParameters(declaredType));
    }
    if (context.isMap(toBuild) && toBuild instanceof DeclaredType declaredType) {
      return ParameterizedTypeName.get(ClassName.get(Map.class), typeParameters(declaredType));
    }
    return TypeName.get(toBuild);
  }

  private TypeName[] typeParameters(DeclaredType type) {
    TypeName[] parameters = new TypeName[type.getTypeArguments().size()];
    for (int i = 0; i < parameters.length; i++) {
      TypeMirror parameterType = type.getTypeArguments().get(i);
      // do not add a wildcard if it's one of the final types where Immutables doesn't add the wildcard
      // for maps, the key uses the same logic as iterable elements, but a wildcard is always added to the value
      boolean mapKey = parameters.length == 2 && i == 0;
      TypeName typeName = resolve(TypeName.get(parameterType));
      if ((parameters.length == 1 || mapKey) && isFinalType(resolve(parameterType))) {
        parameters[i] = typeName;
      } else {
        parameters[i] = WildcardTypeName.subtypeOf(typeName);
      }
    }
    return parameters;
  }

  private boolean isFinalType(TypeMirror type) {
    for (TypeMirror finalType : finalTypes) {
      if (types.isSameType(finalType, type)) {
        return true;
      }
    }
    return false;
  }

}
