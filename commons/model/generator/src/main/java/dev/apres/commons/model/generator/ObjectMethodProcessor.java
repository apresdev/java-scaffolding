package dev.apres.scaffolding.model.generator;

import java.lang.reflect.Type;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.type.TypeKind;

import com.google.common.base.Joiner;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.MethodSpec.Builder;
import com.squareup.javapoet.ParameterSpec;
import com.squareup.javapoet.TypeName;

import dev.apres.scaffolding.flags.BitFlags;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Loop;

// processor for toString, equals and hashCode methods
// makes sure that the methods annotated respect the contract of the method
/* default */ class ObjectMethodProcessor {

  private static final TypeName STRING = TypeName.get(String.class);
  private static final TypeName OBJECT = TypeName.get(Object.class);
  private static final Joiner PARAM_JOINER = Joiner.on(", ");
  private static final String TO_STRING = "toString";
  private static final String EQUALS = "equals";
  private static final String HASH_CODE = "hashCode";

  private static final long TO_STRING_FLAG = 0x1;
  private static final long EQUALS_FLAG = 0x2;
  private static final long HASH_CODE_FLAG = 0x4;

  private final ProcessedType<Model> processed;
  private final Flags<Long> flags = BitFlags.init();

  /* default */ObjectMethodProcessor(ProcessedType<Model> processed) {
    super();
    this.processed = processed;
  }

  /* default */ void processToString(ExecutableElement method, GeneratedModel context) {
    assertOverridingMethod(method, TO_STRING, TO_STRING_FLAG);
    Check.that(STRING.equals(TypeName.get(method.getReturnType())) && method.getParameters().isEmpty())
        .otherwise(() -> SimpleMessage.of(
            "{}: invalid method signature annotated with @Model.ToString, expecting no arguments with String return type: {} {}",
            processed, method.getReturnType(), method
        ));
    context.builder().addMethod(implement(TO_STRING, String.class, context, method));
    flags.add(TO_STRING_FLAG);
  }

  /* default */ void processEquals(ExecutableElement method, GeneratedModel context) {
    assertOverridingMethod(method, EQUALS, EQUALS_FLAG);
    Check.that(method.getReturnType().getKind() == TypeKind.BOOLEAN
               && method.getParameters().size() == 1
               && OBJECT.equals(TypeName.get(method.getParameters().get(0).asType())))
        .otherwise(() -> SimpleMessage.of(
            "{}: invalid method signature annotated with @Model.Equals, expecting a single Object argument and a boolean return type: {} {}",
            processed, method.getReturnType(), method
        ));
    context.builder().addMethod(implement(EQUALS, boolean.class, context, method));
    flags.add(EQUALS_FLAG);
  }

  /* default */ void processHashCode(ExecutableElement method, GeneratedModel context) {
    assertOverridingMethod(method, HASH_CODE, HASH_CODE_FLAG);
    Check.that(method.getReturnType().getKind() == TypeKind.INT && method.getParameters().isEmpty())
        .otherwise(() -> SimpleMessage.of(
            "{}: invalid method signature annotated with @Model.HashCode, expecting no arguments with int return type: {} {}",
            processed, method.getReturnType(), method
        ));
    context.builder().addMethod(implement(HASH_CODE, int.class, context, method));
    flags.add(HASH_CODE_FLAG);
  }

  /* default */ boolean equalsAndHashCodeConsistent() {
    // equals and hashCode should both be overridden together or not at all
    return flags.has(EQUALS_FLAG) && flags.has(HASH_CODE_FLAG)
           || !flags.has(EQUALS_FLAG) && !flags.has(HASH_CODE_FLAG);
  }

  // checks that we can process the method: it hasn't already been declared, and it has a default implementation we can invoke
  private void assertOverridingMethod(ExecutableElement method, String name, long flag) {
    Check.that(!flags.has(flag))
        .otherwise(() -> SimpleMessage.of("{}: only one {} method can be provided per model object", processed, name));
    Check.that(method.getModifiers().contains(Modifier.DEFAULT))
        .otherwise(() -> SimpleMessage.of("{}: methods implementing {} must define a default body: {}", processed, name, method));
  }

  private MethodSpec implement(String name, Type returnType, GeneratedModel context, ExecutableElement method) {
    Iterable<String> args = Loop.map(method.getParameters(), p -> p.getSimpleName().toString());
    Builder builder = MethodSpec.methodBuilder(name)
        .returns(returnType)
        .addParameters(Loop.map(method.getParameters(), ParameterSpec::get))
        .addAnnotation(Override.class)
        .addModifiers(Modifier.PUBLIC)
        .addStatement("return $T.super.$L($L)", context.processed().name(), method.getSimpleName(), PARAM_JOINER.join(args));
    GeneratedProcessor.INSTANCE.process(builder, context.processed().type(), method);
    return builder.build();
  }

}
