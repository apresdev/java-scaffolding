package dev.apres.scaffolding.model.generator;

import java.util.List;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.message.Messages;

class ReturnTypeModelProcessorTest extends BaseModelProcessorTest {

  @ParameterizedTest
  @MethodSource("returnTypes")
  void testReturnTypes(List<String> imports, String type) throws Exception {
    List<String> allImports = ImmutableList.<String>builder()
        .add("java.lang.Override")
        .add("javax.annotation.Nonnull")
        .add("javax.annotation.Nullable")
        .add("javax.annotation.processing.Generated")
        .add("org.immutables.value.Value")
        .add("com.fasterxml.jackson.annotation.JsonProperty")
        .add("com.fasterxml.jackson.databind.annotation.JsonSerialize")
        .addAll(imports)
        .build();
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract {} str();
        }
        """,
        imports(allImports),
        defaultGeneratedModelAnnotations(),
        type
    );
    compile(
        javaFile("MyType", """
                           package dev.apres.scaffolding.model.generator.test;

                           record MyType(String a, int b) {}
                           """),
        javaFile("MyGenericType", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  interface MyGenericType<T> {
                                    T value();
                                  }
                                  """),
        source(Messages.format(
            """
            package dev.apres.scaffolding.model.generator.test;

            {}

            @Model
            public interface MyModel {

              @Nonnull
              @Model.Property(singletonBehaviour = Model.SingletonBehaviour.DENY)
              {} str();

            }
            """,
            imports(ImmutableList.<String>builder()
                        .add("dev.apres.scaffolding.model.annotation.Model", "javax.annotation.Nonnull")
                        .addAll(imports)
                        .build()),
            type
        ))
    )
        .compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  private static Stream<Arguments> returnTypes() {
    String string = "java.lang.String";
    return Stream.<Arguments>builder()
        .add(Arguments.of(List.of("java.util.List", string), "List<String>"))
        .add(Arguments.of(List.of("java.util.Set", string), "Set<String>"))
        .add(Arguments.of(List.of("java.util.Map", string), "Map<String, String>"))
        .add(Arguments.of(List.of("java.util.Optional", string), "Optional<String>"))
        .add(Arguments.of(List.of("java.lang.Object"), "Object"))
        .add(Arguments.of(List.of(), "MyType"))
        .add(Arguments.of(List.of(string), "MyGenericType<String>"))
        .build();
  }

}
