package dev.apres.scaffolding.generator.annotproc;

import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.processing.Generated;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.type.TypeMirror;
import javax.tools.JavaFileObject;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.util.Loop;

// we could just mock everything, but that wouldn't have much value
// instead using a real processor as a proxy to get a real instance of ProcessorContext
class ProcessorContextTest extends BaseTest implements TestAnnotationProcessor {

  private TypeMirror object;
  private TypeMirror string;
  private TypeMirror list;
  private TypeMirror arrayList;
  private TypeMirror immutableList;
  private TypeMirror set;
  private TypeMirror hashSet;
  private TypeMirror immutableSet;
  private TypeMirror map;
  private TypeMirror hashMap;
  private TypeMirror immutableMap;
  private String dir;
  private boolean invoked;

  @BeforeEach
  void beforeEach() throws Exception {
    invoked = false;
    dir = Paths.get("").toAbsolutePath().toString();
  }

  @Test
  void testContext() throws Exception {
    ProcTestProcessor.TESTS.add(context -> {
      object = context.getType(Object.class);
      string = context.getType(String.class);

      list = context.getType(List.class);
      arrayList = context.getType(ArrayList.class);
      immutableList = context.getType(ImmutableList.class);

      set = context.getType(Set.class);
      hashSet = context.getType(HashSet.class);
      immutableSet = context.getType(ImmutableSet.class);

      map = context.getType(Map.class);
      hashMap = context.getType(HashMap.class);
      immutableMap = context.getType(ImmutableMap.class);
    });
    ProcTestProcessor.TESTS.add(this::testIsIterable);
    ProcTestProcessor.TESTS.add(this::testIsMap);
    ProcTestProcessor.TESTS.add(context -> context.info(() -> "note"));
    ProcTestProcessor.TESTS.add(context -> context.warn(() -> "warn"));
    ProcTestProcessor.TESTS.add(context -> context.error(() -> "error"));
    ProcTestProcessor.TESTS.add(context -> Truth.assertThat(context.filer()).isNotNull());
    ProcTestProcessor.TESTS.add(this::testClassAnnotationValue);
    ProcTestProcessor.TESTS.add(this::testClassArrayAnnotationValue);
    ProcTestProcessor.TESTS.add(this::testUnsupportedAnnotationValue);
    ProcTestProcessor.TESTS.add(this::testMissingAnnotationValue);
    ProcTestProcessor.TESTS.add(this::testMissingAnnotation);
    ProcTestProcessor.TESTS.add(this::testCopyResourceOnce);
    compile(javaFile(), List.of(new ProcTestProcessor()))
        .failsToCompile()
        // the processor is invoked twice for some reason
        .withNoteCount(3)
        .withNoteContaining("note")
        .and()
        .withNoteContaining("Copying " + dir + "/src/test/resources/input.txt to mem:///SOURCE_OUTPUT/java/lang/input.txt")
        .and()
        .withWarningCount(2)
        .withWarningContaining("warn")
        .and()
        .withErrorCount(2)
        .withErrorContaining("error");
  }

  @Test
  void testCopyResourceMultipleTimes() throws Exception {
    ProcTestProcessor.TESTS.add(this::testCopyResource);
    RuntimeException ex = Assertions.assertThrows(RuntimeException.class, () -> compile(javaFile(), List.of(new ProcTestProcessor()))
        .failsToCompile());
    Truth.assertThat(ex)
        .hasCauseThat()
        .hasMessageThat()
        .isEqualTo("Error creating resource java.lang/input.txt");
    Truth.assertThat(ex)
        .hasCauseThat()
        .hasCauseThat()
        .hasMessageThat()
        .isEqualTo("Attempt to reopen a file for path /SOURCE_OUTPUT/java/lang/input.txt");
  }

  @Test
  void testCopyMissingResource() throws Exception {
    ProcTestProcessor.TESTS.add(context -> {
      if (!invoked) {
        invoked = true;
        context.copyToResource(context.getTypeElement(Object.class.getName()), "src/test/resources/missing.txt");
      }
    });
    RuntimeException ex = Assertions.assertThrows(RuntimeException.class, () -> compile(javaFile(), List.of(new ProcTestProcessor()))
        .failsToCompile());
    Truth.assertThat(ex)
        .hasCauseThat()
        .hasMessageThat()
        .isEqualTo("Error copying " + dir + "/src/test/resources/missing.txt to resource mem:///SOURCE_OUTPUT/java/lang/missing.txt");
    Truth.assertThat(ex)
        .hasCauseThat()
        .hasCauseThat()
        .isInstanceOf(NoSuchFileException.class);
  }

  private JavaFileObject javaFile() {
    return javaFile("MyClass", """
                               package dev.apres.scaffolding.generator.annotproc.test;

                               import dev.apres.scaffolding.generator.annotproc.ProcTestAnnot;

                               @ProcTestAnnot
                               class MyClass {}
                               """);
  }

  private void testIsIterable(ProcessorContext context) {
    Truth.assertWithMessage("Object is not iterable").that(context.isIterableType(object)).isFalse();
    Truth.assertWithMessage("String is not iterable").that(context.isIterableType(string)).isFalse();

    Truth.assertWithMessage("List is iterable").that(context.isIterableType(list)).isTrue();
    Truth.assertWithMessage("ArrayList is iterable").that(context.isIterableType(arrayList)).isTrue();
    Truth.assertWithMessage("ImmutableList is iterable").that(context.isIterableType(immutableList)).isTrue();

    Truth.assertWithMessage("Set is iterable").that(context.isIterableType(set)).isTrue();
    Truth.assertWithMessage("HashSet is iterable").that(context.isIterableType(hashSet)).isTrue();
    Truth.assertWithMessage("ImmutableSet is iterable").that(context.isIterableType(immutableSet)).isTrue();

    Truth.assertWithMessage("Map is not iterable").that(context.isIterableType(map)).isFalse();
  }

  private void testIsMap(ProcessorContext context) {
    Truth.assertWithMessage("Object is not a map").that(context.isMap(object)).isFalse();
    Truth.assertWithMessage("String is not a map").that(context.isMap(string)).isFalse();

    Truth.assertWithMessage("List is not a map").that(context.isMap(list)).isFalse();
    Truth.assertWithMessage("Set is not a map").that(context.isMap(set)).isFalse();

    Truth.assertWithMessage("Map is a map").that(context.isMap(map)).isTrue();
    Truth.assertWithMessage("HashMap is a map").that(context.isMap(hashMap)).isTrue();
    Truth.assertWithMessage("ImmutableMap is a map").that(context.isMap(immutableMap)).isTrue();
  }

  private void testClassAnnotationValue(ProcessorContext context) {
    AnnotationMirror annotationMirror = myAnnot(context);
    Optional<TypeMirror> value = context.annotationValue(annotationMirror, "type", AnnotationClassValue.INSTANCE);
    Truth.assertWithMessage("value for MyAnnot#type is present").that(value.isPresent()).isTrue();
    Truth.assertWithMessage("value for MyAnnot#type").that(value.get().toString()).isEqualTo("java.lang.String");
  }

  private void testClassArrayAnnotationValue(ProcessorContext context) {
    AnnotationMirror annotationMirror = myAnnot(context);
    Optional<List<TypeMirror>> value = context.annotationValue(annotationMirror, "types", AnnotationClassArrayValue.INSTANCE);
    Truth.assertWithMessage("value for MyAnnot#types is present").that(value.isPresent()).isTrue();
    List<String> values = Loop.map(value.get(), Object::toString);
    Truth.assertWithMessage("value for MyAnnot#types")
        .that(values)
        .containsExactly("java.util.List", "java.util.Set");
  }

  private void testUnsupportedAnnotationValue(ProcessorContext context) {
    AnnotationMirror annotationMirror = myAnnot(context);
    Assertions.assertThrows(
        UnsupportedBranchException.class,
        () -> context.annotationValue(annotationMirror, "string", AnnotationClassValue.INSTANCE)
    );
  }

  private void testMissingAnnotationValue(ProcessorContext context) {
    AnnotationMirror annotationMirror = myAnnot(context);
    Optional<TypeMirror> value = context.annotationValue(annotationMirror, "missing", AnnotationClassValue.INSTANCE);
    Truth.assertWithMessage("value for MyAnnot#missing is missing").that(value.isPresent()).isFalse();
  }

  private void testMissingAnnotation(ProcessorContext context) {
    Optional<AnnotationMirror> annotationMirror = context.findAnnotation(context.getTypeElement(MyType.class.getCanonicalName()), Generated.class);
    Truth.assertWithMessage("MyAnnot mirror for MyType").that(annotationMirror.isPresent()).isFalse();
  }

  private void testCopyResourceOnce(ProcessorContext context) {
    if (!invoked) {
      invoked = true;
      testCopyResource(context);
    }
  }

  private void testCopyResource(ProcessorContext context) {
    context.copyToResource(context.getTypeElement(Object.class.getName()), "src/test/resources/input.txt");
  }

  private AnnotationMirror myAnnot(ProcessorContext context) {
    Optional<AnnotationMirror> annotationMirror = context.findAnnotation(context.getTypeElement(MyType.class.getCanonicalName()), MyAnnot.class);
    Truth.assertWithMessage("Generated mirror for MyType").that(annotationMirror.isPresent()).isTrue();
    return annotationMirror.get();
  }

  @interface MyAnnot {

    Class<?> type();

    Class<?>[] types();

    String string();

    Class<?> missing() default Object.class;

  }

  @MyAnnot(type = String.class, types = { List.class, Set.class }, string = "str")
  static class MyType {}

}
