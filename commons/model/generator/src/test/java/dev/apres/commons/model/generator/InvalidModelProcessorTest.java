package dev.apres.scaffolding.model.generator;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.message.Messages;

class InvalidModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testCompileModelClass() throws Exception {
    compile("""
            package dev.apres.scaffolding.model.generator.test;

            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public class MyModel {

              public String str;

              MyModel(String str) {
                super();
                this.str = str;
              }

              public String str() {
                return str;
              }

            }
            """
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("Model objects must be declared as an interface, can't process: dev.apres.scaffolding.model.generator.test.MyModel");
  }

  @ParameterizedTest
  @MethodSource("annotationOnNonModelProperty")
  void testAnnotationOnNonModelProperty(String annotation, String method) throws Exception {
    compile(Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          String str();

          @Nonnull
          @Model.{}
          {};

        }
        """, annotation, method)
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining(Messages.format(
            """
            {} only makes sense on public, non-static, no-arg method returning a non-void value. \
            It makes no sense on dev.apres.scaffolding.model.generator.test.MyModel#badMethod""",
            annotation
        ));
  }

  @ParameterizedTest
  @ValueSource(strings = { COMPUTED, LAZY })
  void testComputedWithoutDefaultBody(String type) throws Exception {
    compile(Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import javax.annotation.Nonnull;

        @Model
        public interface MyModel {
          @Model.Property(type = Model.PropertyType.{})
          @Nonnull
          String str();
        }
        """, type)
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             Computed model properties must be defined with a default method providing the computed value: \
                             dev.apres.scaffolding.model.generator.test.MyModel#str""");
  }

  @Test
  void testIgnoreWithoutDefault() throws Exception {
    compile(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import javax.annotation.Nonnull;

        @Model
        public interface MyModel {
          @Model.Ignore
          @Nonnull
          String str();
        }
        """).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             Methods annotated with @ModelIgnore should have a default implementation: \
                             dev.apres.scaffolding.model.generator.test.MyModel#str()""");
  }

  @ParameterizedTest
  @MethodSource("invalidModelMethodSignature")
  void testInvalidModelMethodSignature(String annotation, String method, String error) throws Exception {
    compile(Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          String str();

          @Model.{}
          {}

        }
        """, annotation, method)
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining(error);
  }

  @ParameterizedTest
  @MethodSource("modelAnnotationAndObjectAnnotation")
  void testModelAnnotationAndObjectAnnotation(String modelAnnotation, String objectAnnotation) throws Exception {
    compile(Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          @Model.{}
          @Model.{}
          String str();

        }
        """, modelAnnotation, objectAnnotation)
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             Model properties cannot be annotated with @Model.ToString, @Model.Equals or @Model.HashCode: \
                             dev.apres.scaffolding.model.generator.test.MyModel#str()""");
  }

  @ParameterizedTest
  @MethodSource("multipleObjectAnnotations")
  void testMultipleObjectAnnotations(String annotation, String method1, String method2, String name) throws Exception {
    compile(Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Model.{}
          {}

          @Model.{}
          {};

        }
        """, annotation, method1, annotation, method2)
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining(Messages.format(
            "dev.apres.scaffolding.model.generator.test.MyModel: only one {} method can be provided per model object",
            name
        ));
  }

  @Test
  void testAnyOnNonMapProperty() throws Exception {
    compile(
        """
        package dev.apres.scaffolding.model.generator.test;

        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          @Model.Property(usage = Model.PropertyUsage.ANY)
          String any();

        }
        """
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             The any flag on @Property only makes sense on map properties with String keys and Object values, not: \
                             dev.apres.scaffolding.model.generator.test.MyModel#any() returning java.lang.String""");
  }

  @Test
  void testAnyOnMapPropertyWithNonStringKeys() throws Exception {
    compile(
        """
        package dev.apres.scaffolding.model.generator.test;

        import java.util.Map;
        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          @Model.Property(usage = Model.PropertyUsage.ANY)
          Map<Object, Object> any();

        }
        """
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             The any flag on @Property only makes sense on map properties with String keys and Object values, not: \
                             dev.apres.scaffolding.model.generator.test.MyModel#any() returning java.util.Map<java.lang.Object,java.lang.Object""");
  }

  @Test
  void testAnyOnMapPropertyWithNonObjectValues() throws Exception {
    compile(
        """
        package dev.apres.scaffolding.model.generator.test;

        import java.util.Map;
        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          @Model.Property(usage = Model.PropertyUsage.ANY)
          Map<String, String> any();

        }
        """
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             The any flag on @Property only makes sense on map properties with String keys and Object values, not: \
                             dev.apres.scaffolding.model.generator.test.MyModel#any() returning java.util.Map<java.lang.String,java.lang.String""");
  }

  @Test
  void testAnyOnParameterizedNonMapProperty() throws Exception {
    compile(
        """
        package dev.apres.scaffolding.model.generator.test;

        import java.util.List;
        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          @Model.Property(usage = Model.PropertyUsage.ANY)
          List<String> any();

        }
        """
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             The any flag on @Property only makes sense on map properties with String keys and Object values, not: \
                             dev.apres.scaffolding.model.generator.test.MyModel#any() returning java.util.List<java.lang.String""");
  }

  @Test
  void testMultipleAnyProperties() throws Exception {
    compile(
        """
        package dev.apres.scaffolding.model.generator.test;

        import java.util.Map;
        import javax.annotation.Nonnull;
        import dev.apres.scaffolding.model.annotation.Model;

        @Model
        public interface MyModel {

          @Nonnull
          @Model.Property(usage = Model.PropertyUsage.ANY)
          Map<String, Object> any1();

          @Nonnull
          @Model.Property(usage = Model.PropertyUsage.ANY)
          Map<String, Object> any2();

        }
        """
    ).failsToCompile()
        .withErrorCount(1)
        .withErrorContaining("""
                             Only one property can be marked with any=true: \
                             any1 and any2 marked in dev.apres.scaffolding.model.generator.test.MyModel""");
  }

  private static Stream<Arguments> annotationOnNonModelProperty() {
    List<String> nonModelPropertyMethods = List.of(
        "void badMethod()",
        "String badMethod(String arg)"
    );
    List<String> invalidMethods = List.of(
        "private String badMethod()",
        "static String badMethod()",
        "private static String badMethod()"
    );
    Stream.Builder<Arguments> stream = Stream.builder();
    for (String method : nonModelPropertyMethods) {
      for (String annotation : MODEL_ANNOTATIONS) {
        stream.add(Arguments.of(annotation, method));
      }
    }
    for (String method : invalidMethods) {
      for (String annotation : MODEL_ANNOTATIONS) {
        stream.add(Arguments.of(annotation, method));
      }
      for (String annotation : OBJECT_ANNOTATION) {
        stream.add(Arguments.of(annotation, method));
      }
    }
    return stream.build();
  }

  private static Stream<Arguments> invalidModelMethodSignature() {
    String model = "dev.apres.scaffolding.model.generator.test.MyModel: ";
    String invalidToString = "invalid method signature annotated with @Model.ToString, expecting no arguments with String return type: ";
    String invalidEquals = "invalid method signature annotated with @Model.Equals, expecting a single Object argument and a boolean return type: ";
    String invalidHashCode = "invalid method signature annotated with @Model.HashCode, expecting no arguments with int return type: ";

    return Stream.<Arguments>builder()
        .add(Arguments.of(
            TO_STRING,
            "default String myString(String arg) { return str(); }",
            model + invalidToString + "java.lang.String myString(java.lang.String)"
        ))
        .add(Arguments.of(
            TO_STRING,
            "default void myString() {}",
            model + invalidToString + "void myString()"
        ))
        .add(Arguments.of(
            TO_STRING,
            "default Object myString() { return str(); }",
            model + invalidToString + "java.lang.Object myString()"
        ))
        .add(Arguments.of(
            TO_STRING,
            "String myString();",
            model + "methods implementing toString must define a default body: myString()"
        ))

        .add(Arguments.of(
            EQUALS,
            "default boolean myEquals(String other) { return true; }",
            model + invalidEquals + "boolean myEquals(java.lang.String)"
        ))
        .add(Arguments.of(
            EQUALS,
            "default int myEquals(Object other) { return true; }",
            model + invalidEquals + "int myEquals(java.lang.Object)"
        ))
        .add(Arguments.of(
            EQUALS,
            "default boolean myEquals(Object arg1, Object arg2) { return true; }",
            model + invalidEquals + "boolean myEquals(java.lang.Object,java.lang.Object)"
        ))
        .add(Arguments.of(
            EQUALS,
            "boolean myEquals(Object other);",
            model + "methods implementing equals must define a default body: myEquals(java.lang.Object)"
        ))

        .add(Arguments.of(
            HASH_CODE,
            "default boolean myHashCode() { return true; }",
            model + invalidHashCode + "boolean myHashCode()"
        ))
        .add(Arguments.of(
            HASH_CODE,
            "default int myHashCode(Object other) { return 1; }",
            model + invalidHashCode + "int myHashCode(java.lang.Object)"
        ))
        .add(Arguments.of(
            HASH_CODE,
            "int myHashCode();",
            model + "methods implementing hashCode must define a default body: myHashCode()"
        ))
        .build();
  }

  private static Stream<Arguments> modelAnnotationAndObjectAnnotation() {
    Stream.Builder<Arguments> stream = Stream.builder();
    for (String modelAnnotation : MODEL_ANNOTATIONS) {
      if (IGNORE.equals(modelAnnotation)) {
        continue;
      }
      for (String objectAnnotation : OBJECT_ANNOTATION) {
        stream.add(Arguments.of(modelAnnotation, objectAnnotation));
      }
    }
    return stream.build();
  }

  private static Stream<Arguments> multipleObjectAnnotations() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(
            TO_STRING,
            "default String str1() { return \"v1\"; }",
            "default String str2() { return \"v2\"; }",
            "toString"
        ))
        .add(Arguments.of(
            EQUALS,
            "default boolean eq1(Object other) { return true; }",
            "default boolean eq2(Object other) { return false; }",
            "equals"
        ))
        .add(Arguments.of(
            HASH_CODE,
            "default int hash1() { return 1; }",
            "default int hash2() { return 2; }",
            "hashCode"
        ))
        .build();
  }

}
