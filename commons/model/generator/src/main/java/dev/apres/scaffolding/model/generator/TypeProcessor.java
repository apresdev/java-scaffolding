package dev.apres.scaffolding.model.generator;

import java.util.List;
import javax.annotation.Nonnull;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeVariableName;

// processor to add the interface implemented (the processed class with the @Model annotation), along with any type parameters
// implements MyModel or implements MyModel<T>, which assumes that the generated class declares <T> or <T extends MyOtherType>
/* default */ final class TypeProcessor implements DelegateTypeProcessor {

  /* default */ static final TypeProcessor INSTANCE = new TypeProcessor();

  private TypeProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModel modelType) {
    TypeElement type = modelType.processed().type();
    List<? extends TypeParameterElement> parameters = type.getTypeParameters();
    TypeName modelClass;
    if (parameters.isEmpty()) {
      modelClass = ClassName.get(type);
    } else {
      TypeName[] parameterTypes = new TypeName[parameters.size()];
      for (int i = 0; i < parameters.size(); i++) {
        TypeParameterElement parameter = parameters.get(i);
        TypeVariableName paramType = TypeVariableName.get(parameter);
        modelType.builder().addTypeVariable(paramType);
        parameterTypes[i] = TypeName.get(parameter.asType());
      }
      modelClass = ParameterizedTypeName.get(ClassName.get(type), parameterTypes);
    }
    modelType.builder().addSuperinterface(modelClass);
  }

}
