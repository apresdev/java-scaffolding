package dev.apres.scaffolding.model.generator;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.FieldSpec;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.TypeVariableName;
import com.squareup.javapoet.WildcardTypeName;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.property.PropertyResolver;
import dev.apres.scaffolding.type.ValueAndType;
import dev.apres.scaffolding.type.ValueType;
import dev.apres.scaffolding.util.Loop;

// processor to implement PropertyBasedObject, if enabled
@SuppressWarnings({ "PMD.ExcessiveImports", "PMD.CouplingBetweenObjects" })
/* default */ final class PropertyProcessor implements DelegateTypeProcessor {

  // name of the parameter for the name of the property to lookup
  private static final String NAME = "name";
  // name of the parameter for the new value of the property to set
  private static final String VALUE = "value";
  // name of the type variable used for the return type of the getTopLevel methode and type of the value of the withTopLevel method
  private static final TypeVariableName TYPE_VARIABLE = TypeVariableName.get("V");

  // name of the constants added to the class with name of the known properties in the model, and their aliases
  private static final String WRITABLE_PROPERTIES = "WRITABLE_PROPERTIES";
  private static final String PROPERTIES = "PROPERTIES";
  private static final String ALL_PROPERTIES = "ALL_PROPERTIES";
  private static final String PROPERTY_TYPES = "PROPERTY_TYPES";

  // frequently used types for the code generation
  private static final TypeName STRING = ClassName.get(String.class);
  private static final TypeName SET_OF_STRINGS = ParameterizedTypeName.get(Set.class, String.class);
  private static final TypeName MAP_OF_VALUE_TYPES = ParameterizedTypeName.get(Map.class, String.class, ValueType.class);
  private static final TypeName ITERABLE_OF_ENTRIES = ParameterizedTypeName.get(
      ClassName.get(Iterable.class),
      ParameterizedTypeName.get(ClassName.get(Entry.class), STRING, ClassName.get(Object.class))
  );

  /* default */ static final PropertyProcessor INSTANCE = new PropertyProcessor();

  private PropertyProcessor() {
    super();
  }

  @Override
  public void process(@Nonnull GeneratedModel modelType) {
    if (implementsPropertyBasedAccess(modelType.context(), modelType.processed())) {
      // find properties that can be accessed by their names
      List<NamedProperty> properties = propertiesAccessibleByName(modelType);

      // add constants to the generated model with the list of known property names accessible
      TypeSpec.Builder builder = modelType.builder();
      builder.addField(buildConstantSetOfProperties(
              WRITABLE_PROPERTIES,
              // this will contain the primary name for each property that is not the 'any' map or read only
              Loop.filterThenMap(properties, p -> !p.any() && !p.readOnly(), NamedProperty::name, EnumFlags.empty()),
              null
          ))
          .addField(buildConstantSetOfProperties(
              PROPERTIES,
              // this will contain the primary name for each property that is not the 'any' map
              Loop.filterThenMap(properties, p -> !p.any() && p.readOnly(), NamedProperty::name, EnumFlags.empty()),
              WRITABLE_PROPERTIES
          ))
          .addField(buildConstantSetOfProperties(
              ALL_PROPERTIES,
              // this will contain all the properties declared above, plus all the aliases discovered for each property
              properties.stream()
                  .map(NamedProperty::aliases)
                  .flatMap(Collection::stream)
                  .collect(ImmutableSet.toImmutableSet()),
              PROPERTIES
          ))
          .addField(buildPropertyValueTypeMap(properties));

      // the type of the model class
      TypeName type = TypeName.get(modelType.processed().type().asType());
      String any = null;
      for (NamedProperty property : properties) {
        // for each property that are not computed declare a method to update the value
        // the implementation will be taken care of by Immutables
        // MyModel withMyProperty(MyPropertyType myProperty);
        if (!property.readOnly()) {
          builder.addMethod(withProperty(type, property));
        }
        if (property.any()) {
          // remember the name of the 'any' property, if defined
          any = property.javaName();
        }
      }

      // implement the getTopLevel, withTopLevel, propertyNames, propertyNamesAndAliases and entries from PropertyBasedModelObject
      builder.addMethod(getTopLevel(properties))
          .addMethod(withTopLevel(type, properties))
          .addMethod(propertiesAccessor(any, "propertyNames", PROPERTIES))
          .addMethod(propertiesAccessor(any, "propertyNamesAndAliases", ALL_PROPERTIES))
          .addMethod(propertiesAccessor(any, "writablePropertyNames", WRITABLE_PROPERTIES))
          .addMethod(entries(properties));
    }
  }

  // checks if the model implements PropertyBasedObject, or if any of the implemented interfaces does
  private boolean implementsPropertyBasedAccess(ProcessorContext context, ProcessedType<Model> type) {
    TypeMirror inf = context.getType(PropertyBasedObject.class);
    return implementsPropertyBasedAccess(context.types(), inf, type.type());
  }

  // checks if a type implements inf, recursively
  private boolean implementsPropertyBasedAccess(Types types, TypeMirror inf, TypeElement type) {
    for (TypeMirror implemented : type.getInterfaces()) {
      if (types.isAssignable(implemented, inf) || implementsPropertyBasedAccess(types, inf, (TypeElement) types.asElement(implemented))) {
        return true;
      }
    }
    return false;
  }

  // list properties in the model with allowAccessByName=true
  private List<NamedProperty> propertiesAccessibleByName(GeneratedModel modelType) {
    return Loop.mapThenFilter(
        modelType.properties(),
        NamedProperty::new,
        NamedProperty::allowAccessByName,
        EnumFlags.empty()
    );
  }

  // generates: private static final Set<String> NAME = ImmutableSet.<String>builder()...
  private FieldSpec buildConstantSetOfProperties(String name, Iterable<String> values, String appendTo) {
    return FieldSpec.builder(SET_OF_STRINGS, name)
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
        .initializer(buildSetOfValues(values, appendTo))
        .build();
  }

  // generates:
  // ImmutableSet.<String>builder()
  //   .addAll(PROPERTIES) // if appendTo is provided
  //   .add("name1")
  //   .add("name2")
  //   .build()
  private CodeBlock buildSetOfValues(Iterable<String> values, String appendTo) {
    CodeBlock.Builder codeBlock = CodeBlock.builder();
    codeBlock.add("$T.<$T>builder()\n", ImmutableSet.class, String.class);
    if (appendTo != null) {
      codeBlock.add(".addAll($L)\n", appendTo);
    }
    for (String value : values) {
      codeBlock.add("  .add($S)\n", value);
    }
    return codeBlock.add("  .build()").build();
  }

  // generates: private static final Map<String, ValueType> PROPERTY_TYPES = ImmutableMap.<String, ValueType>builder()...
  private FieldSpec buildPropertyValueTypeMap(Iterable<? extends NamedProperty> properties) {
    return FieldSpec.builder(MAP_OF_VALUE_TYPES, PROPERTY_TYPES)
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
        .initializer(buildMapOfValueTypes(properties))
        .build();
  }

  // generates:
  // ImmutableMap.<String, ValueType>builder()
  //   .put("name1", ValueAndType.typeFor(Type1.class))
  //   .put("name2", ValueAndType.typeFor(Type2.class))
  //   ...
  //   .build()
  private CodeBlock buildMapOfValueTypes(Iterable<? extends NamedProperty> properties) {
    CodeBlock.Builder codeBlock = CodeBlock.builder();
    codeBlock.add("$T.<$T, $T>builder()\n", ImmutableMap.class, String.class, ValueType.class);
    for (NamedProperty property : properties) {
      codeBlock.add("  .put($S, $L)\n", property.name(), buildPropertyValueType(property.type()));
    }
    return codeBlock.add("  .build()").build();
  }

  // generates: ValueAndType.typeFor(MyType.class)
  private CodeBlock buildPropertyValueType(TypeName type) {
    if (type instanceof ParameterizedTypeName parameterizedType) {
      CodeBlock.Builder arguments = CodeBlock.builder()
          .add("$T.<$T>builder()", ImmutableList.class, ValueType.class);
      for (TypeName argument : parameterizedType.typeArguments) {
        arguments.add("\n    .add($L)", buildPropertyValueType(argument));
      }
      return CodeBlock.of(
          "$T.parameterizedTypeFor($T.class, $L)",
          ValueAndType.class,
          parameterizedType.rawType,
          arguments.add("\n  .build()").build()
      );
    }
    if (type instanceof WildcardTypeName wildcardType) {
      return buildPropertyValueType(wildcardType.upperBounds.get(0));
    }
    return CodeBlock.of("$T.typeFor($T.class)", ValueAndType.class, type);
  }

  // generates: public abstract MyModel withMyProperty(MyPropertyType myProperty);
  private MethodSpec withProperty(TypeName type, NamedProperty property) {
    return MethodSpec.methodBuilder(Messages.format("with{}", property.capitalizedName()))
        .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
        .addParameter(property.type(), property.javaName())
        .returns(type)
        .build();
  }

  // generates the getTopLevel method implementation from PropertyBasedObject
  // @Override
  // @Nullable
  // public <V> V getTopLevel(String name) {
  //   return (V) switch(name) {
  //     case "myProperty1" -> myProperty1();
  //     case "myProperty2" -> myProperty2();
  //     ...
  //     default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
  //   };
  // }
  // if the property is the 'any' map, then the default case is: default -> any().get(name);
  private MethodSpec getTopLevel(Iterable<? extends NamedProperty> properties) {
    return MethodSpec.methodBuilder("getTopLevel")
        .addAnnotation(Override.class)
        .addAnnotation(Nullable.class)
        .addAnnotation(JavaPoet.suppressUnchecked())
        .addModifiers(Modifier.PUBLIC)
        .addTypeVariable(TYPE_VARIABLE)
        .returns(TYPE_VARIABLE)
        .addParameter(STRING, NAME)
        .addCode(CodeBlock
                     .builder()
                     .add("$L;", switchBlock(
                         properties,
                         property -> property.boxedType()
                             .map(typeName -> CodeBlock.of("($T) $L()", typeName, property.javaName()))
                             .orElseGet(() -> CodeBlock.of("$L()", property.javaName())),
                         any -> CodeBlock.of("$L().get($L)", any, NAME),
                         false
                     ))
                     .build())
        .build();
  }

  // generates the withTopLevel method implementation from PropertyBasedObject
  // @Override
  // @Nullable
  // public <V> MyModel withTopLevel(String name, V value) {
  //   return switch(name) {
  //     case "myProperty1" -> withMyProperty1((MyProperty1Type) value);
  //     case "myProperty2" -> withMyProperty2((MyProperty1Type) value);
  //     ...
  //     default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
  //   };
  // }
  // if the property is the 'any' map, then the default case is: default -> (MyModel) with("any." + name, value);
  private MethodSpec withTopLevel(TypeName type, Iterable<? extends NamedProperty> properties) {
    return MethodSpec.methodBuilder("withTopLevel")
        .addAnnotation(Override.class)
        .addAnnotation(Nonnull.class)
        .addAnnotation(JavaPoet.suppressWarnings(JavaPoet.UNCHECKED, "cast"))
        .addModifiers(Modifier.PUBLIC)
        .addTypeVariable(TYPE_VARIABLE)
        .returns(type)
        .addParameter(STRING, NAME)
        .addParameter(TYPE_VARIABLE, VALUE)
        .addCode(CodeBlock
                     .builder()
                     .add("$L;", switchBlock(
                         properties,
                         property -> CodeBlock.of(
                             "with$L($L.get($S).cast($L))",
                             property.capitalizedName(),
                             PROPERTY_TYPES,
                             property.name(),
                             VALUE
                         ),
                         any -> CodeBlock.of("($T) with(\"$L.\" + $L, $L)", type, any, NAME, VALUE),
                         true
                     ))
                     .build())
        .build();
  }

  // generates the switch block for both getTopLevel and withTopLevel methods
  private CodeBlock switchBlock(
      Iterable<? extends NamedProperty> properties, // the properties to loop through
      Function<? super NamedProperty, CodeBlock> result, // the code for each case statement
      Function<? super String, CodeBlock> anyAccessor, // the code for the default case if the 'any' map is defined
      boolean skipComputed // false for get, true for with, computed values can't be set
  ) {
    CodeBlock.Builder code = CodeBlock.builder();
    code.beginControlFlow("switch($L)", NAME);

    String any = null;
    boolean none = true;
    for (NamedProperty property : properties) {
      if (skipComputed && property.readOnly()) {
        continue;
      }
      none = false;
      if (property.any()) {
        any = property.javaName();
      }
      code.addStatement(caseBlock(property, result));
    }
    if (none) {
      // if there are no properties that can be accessed by name throw an exception
      return unknownProperty();
    }

    // if there is no 'any' map, throw aen exception for the default case, otherwise look up in it
    code.addStatement("default -> $L", any == null ? unknownProperty() : anyAccessor.apply(any));

    code.endControlFlow();

    if (skipComputed) {
      return CodeBlock.of("return $L", code.build());
    }
    return CodeBlock.of("return (V) $L", code.build());
  }

  private CodeBlock caseBlock(NamedProperty property, Function<? super NamedProperty, CodeBlock> result) {
    CodeBlock.Builder caseBlock = CodeBlock.builder()
        .add("case ");
    boolean notFirst = false;
    for (String name : property.names()) {
      if (notFirst) {
        caseBlock.add(", ");
      }
      caseBlock.add("$S", name);
      notFirst = true;
    }
    caseBlock.add(" -> $L", result.apply(property));
    return caseBlock.build();
  }

  private CodeBlock unknownProperty() {
    return CodeBlock.of("throw $T.INSTANCE.unknown($L, getClass())", PropertyResolver.class, NAME);
  }

  // generates the propertyNames and propertyNamesAndAliases implementation from PropertyBasedObject
  // @Override
  // @Nonnull
  // public Set<String> propertyNames() {
  //   return PROPERTIES;
  // }
  //
  // or if the 'any' map is defined:
  // @Override
  // @Nonnull
  // public Set<String> propertyNames() {
  //   return ImmutableSet.<String>builder()
  //       .addAll(PROPERTIES)
  //       .addAll(any().keySet())
  //       .build();
  // }
  private MethodSpec propertiesAccessor(String anyProperty, String name, String result) {
    CodeBlock codeBlock;
    if (anyProperty == null) {
      codeBlock = CodeBlock.of("return $L", result);
    } else {
      codeBlock = CodeBlock.builder()
          .add("return $T.<$T>builder()\n", ImmutableSet.class, String.class)
          .add(".addAll($L)\n", result)
          .add(".addAll($L().keySet())\n", anyProperty)
          .add(".build()")
          .build();
    }
    return MethodSpec.methodBuilder(name)
        .addAnnotation(Override.class)
        .addAnnotation(Nonnull.class)
        .addModifiers(Modifier.PUBLIC)
        .returns(SET_OF_STRINGS)
        .addStatement(codeBlock)
        .build();
  }

  // generates the entries method from PropertyBasedObject
  // @Override
  // @Nonnull
  // public Iterable<Map.Entry<String, Object>> entries() {
  //   var entries = ImmutableList.<Map.Entry<String, Object>>builder();
  //   entries.add(new AbstractMap.SimpleImmutableEntry<>("myProperty1", myProperty1()));
  //   entries.add(new AbstractMap.SimpleImmutableEntry<>("myProperty2", myProperty2()));
  //   ....
  //   return entries.build();
  // }
  // if the 'any' map is defined, adds:
  // for (Map.Entry<String, ?> entry : any().entrySet()) {
  //   entries.add(new AbstractMap.SimpleImmutableEntry<>(entry.getKey(), entry.getValue()));
  // }
  private MethodSpec entries(Iterable<? extends NamedProperty> properties) {
    CodeBlock.Builder entries = CodeBlock.builder()
        .addStatement("var entries = $T.<$T<$T, $T>>builder()", ImmutableList.class, Entry.class, STRING, Object.class);
    String any = null;
    for (NamedProperty property : properties) {
      if (property.any()) {
        // remember the name of the 'any' map, if defined
        any = property.javaName();
      } else {
        entries.addStatement("entries.add(new $T<>($S, $L()))", SimpleImmutableEntry.class, property.name(), property.javaName());
      }
    }
    if (any != null) {
      // we need to iterate through the entries rather than just entries.addAll(any().entrySet()) because although we most of the time expect the
      // 'any' map to be Map<String, Object>, if it is declared transient, we do allow Map<String, String> or any value type.
      // and we can't add Iterable<Entry<String, String>> to Iterable<Entry<String, Object>>, but by iterating the value can be added as an object
      entries.beginControlFlow("for ($T<$T, ?> entry : $L().entrySet())", Entry.class, String.class, any);
      entries.addStatement("entries.add(new $T<>(entry.getKey(), entry.getValue()))", SimpleImmutableEntry.class);
      entries.endControlFlow();
    }
    entries.addStatement("return entries.build()");
    return MethodSpec.methodBuilder("entries")
        .addAnnotation(Override.class)
        .addAnnotation(Nonnull.class)
        .addModifiers(Modifier.PUBLIC)
        .returns(ITERABLE_OF_ENTRIES)
        .addCode(entries.build())
        .build();
  }

}
