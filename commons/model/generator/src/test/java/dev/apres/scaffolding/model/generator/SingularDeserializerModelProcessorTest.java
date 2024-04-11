package dev.apres.scaffolding.model.generator;

import java.util.List;
import java.util.stream.Stream;
import javax.tools.JavaFileObject;

import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.message.Messages;

class SingularDeserializerModelProcessorTest extends BaseModelProcessorTest {

  @ParameterizedTest
  @MethodSource("testCases")
  void testSingletonDeserializer(String collection, String element, String typeWrapper, List<String> toImport) throws Exception {
    compile(model(collection, element), otherType(), parameterizedType())
        .compilesWithoutError()
        .and()
        .generatesSources(
            expected(impl(toImport, collection, element)),
            javaFile("_MyModel_children_Deserializer", deserializer(toImport, collection, element, typeWrapper))
        );
  }

  @ParameterizedTest
  @MethodSource("parameterizedTestCases")
  void testParameterizedSingletonDeserializer(
      String type1, String type2,
      String var1, String var2,
      String bound1, String bound2,
      String deserializerImport, String typeWrapper
  ) throws Exception {
    compile(
        source(Messages.format(
            """
            package dev.apres.scaffolding.model.generator.test;

            import java.util.List;
            import dev.apres.scaffolding.model.annotation.Model;
            import javax.annotation.Nonnull;
            @Model
            public interface MyModel<{}, {}> {
              @Model.Property(singular = "child")
              @Nonnull
              List<MyParameterizedType<{}, {}>> children();
            }
            """, type1, type2, var1, var2)),
        otherType(),
        parameterizedType()
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            expected(Messages.format(
                """
                package dev.apres.scaffolding.model.generator.test;

                {}
                {}
                public abstract class _MyModel_Model<{}, {}> implements MyModel<{}, {}> {
                  @Override
                  @Generated({
                    "dev.apres.scaffolding.model.generator.test.MyModel#children",
                    "dev.apres.scaffolding.model.generator.ModelProcessor"
                  })
                  @Nonnull
                  @JsonProperty("children")
                  @JsonAlias({ "child" })
                  @JsonDeserialize(using = _MyModel_children_Deserializer.class)
                  public abstract List<MyParameterizedType<{}, {}>> children();
                }
                """,
                imports(ImmutableList.<String>builder()
                            .addAll(implImports())
                            .add("java.util.List")
                            .build()),
                modelAnnotations(true, SAME, "\"child:children\"", SECRET, true),
                type1, type2, var1, var2, var1, var2
            )),
            javaFile(
                "_MyModel_children_Deserializer",
                Messages.format(
                    """
                    package dev.apres.scaffolding.model.generator.test;

                    {}

                    @Generated({
                      "dev.apres.scaffolding.model.generator.test.MyModel#children()",
                      "dev.apres.scaffolding.model.generator.ModelProcessor"
                    })
                    class _MyModel_children_Deserializer extends JsonDeserializer<List<MyParameterizedType<{}, {}>>> {
                      @Override
                      @SuppressWarnings({ "unchecked" })
                      public List<MyParameterizedType<{}, {}>> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
                        return SingletonOrCollectionDeserializer.deserialize(
                            parser,
                            context,
                            List.class,
                            {},
                            List::of,
                            true
                            );
                      }
                    }
                    """,
                    imports(ImmutableList.<String>builder()
                                .addAll(deserializerImports())
                                .add("java.util.List")
                                .add(deserializerImport)
                                .build()),
                    bound1, bound2, bound1, bound2, typeWrapper
                )
            )
        );
  }

  @Test
  void testComputedList() throws Exception {
    compile(
        source("""
               package dev.apres.scaffolding.model.generator.test;

               import java.util.List;
               import dev.apres.scaffolding.model.annotation.Model;
               import javax.annotation.Nonnull;
               @Model
               public interface MyModel {
                 @Model.Property(type = Model.PropertyType.COMPUTED)
                 @Nonnull
                 default List<String> values() {
                   return List.of();
                 }
               }
               """)
    )
        .compilesWithoutError()
        .withNoteCount(1)
        .and()
        .generatesSources(
            expected(Messages.format(
                """
                package dev.apres.scaffolding.model.generator.test;

                import com.fasterxml.jackson.annotation.JsonIgnore;
                import com.fasterxml.jackson.databind.annotation.JsonSerialize;
                import java.lang.Override;
                import java.lang.String;
                import java.util.List;
                import javax.annotation.Nonnull;
                import javax.annotation.Nullable;
                import javax.annotation.processing.Generated;
                import org.immutables.value.Value;

                {}
                public abstract class _MyModel_Model implements MyModel {
                  @Override
                  @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#values", "dev.apres.scaffolding.model.generator.ModelProcessor" })
                  @Nonnull
                  @Value.Derived
                  @JsonIgnore
                  public List<String> values() {
                    return MyModel.super.values();
                  }
                }
                """,
                modelAnnotations(true, SAME, EMPTY, SECRET, true)
            ))
        );
  }

  @Test
  void testSingletonDeserializerFromGenericParentModel() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.util.List;
                                  import dev.apres.scaffolding.model.annotation.Model;

                                  interface MyParentModel<T> {
                                    @Model.Property(singular = "child")
                                    List<T> children();
                                  }
                                  """),
        source("""
               package dev.apres.scaffolding.model.generator.test;

               import dev.apres.scaffolding.model.annotation.Model;

               @Model
               public interface MyModel extends MyParentModel<String> {}
               """)
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            expected(impl(List.of("java.lang.String"), "List", "String", "MyParentModel")),
            javaFile(
                "_MyModel_children_Deserializer",
                deserializer(List.of("java.lang.String"), "List", "String", simpleTypeWrapper("String"), "MyParentModel")
            )
        );
  }

  @Test
  void testSingletonDeserializerFromParameterizedParentModel() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  import dev.apres.scaffolding.model.annotation.Model;

                                  interface MyParentModel<T> {
                                    @Model.Property(singular = "child")
                                    T children();
                                  }
                                  """),
        source("""
               package dev.apres.scaffolding.model.generator.test;

               import java.util.List;
               import dev.apres.scaffolding.model.annotation.Model;

               @Model
               public interface MyModel extends MyParentModel<List<String>> {}
               """)
    )
        .compilesWithoutError()
        .and()
        .generatesSources(
            expected(impl(List.of("java.lang.String"), "List", "String", "MyParentModel")),
            javaFile(
                "_MyModel_children_Deserializer",
                deserializer(List.of("java.lang.String"), "List", "String", simpleTypeWrapper("String"), "MyParentModel")
            )
        );
  }

  private JavaFileObject model(String collection, String element) {
    return javaFile(
        "MyModel",
        Messages.format("""
                        package dev.apres.scaffolding.model.generator.test;

                        import java.util.{};
                        import dev.apres.scaffolding.model.annotation.Model;
                        import javax.annotation.Nonnull;

                        @Model
                        public interface MyModel {
                          @Model.Property(singular = "child")
                          @Nonnull
                          {}<{}> children();
                        }
                        """, collection, collection, element)
    );
  }

  private JavaFileObject otherType() {
    return javaFile(
        "MyOtherType",
        """
        package dev.apres.scaffolding.model.generator.test;

        class MyOtherType {}
        """
    );
  }

  private JavaFileObject parameterizedType() {
    return javaFile(
        "MyParameterizedType",
        """
        package dev.apres.scaffolding.model.generator.test;

        class MyParameterizedType<T, U> {}
        """
    );
  }

  private String impl(List<String> toImport, String collection, String element) {
    return impl(toImport, collection, element, "MyModel");
  }

  private String impl(List<String> toImport, String collection, String element, String declaredIn) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.{}#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          @JsonAlias({ "child" })
          @JsonDeserialize(using = _MyModel_children_Deserializer.class)
          public abstract {}<{}> children();
        }
        """, imports(ImmutableList.<String>builder()
                         .addAll(implImports())
                         .addAll(toImport)
                         .add("java.util." + collection)
                         .build()),
        modelAnnotations(true, SAME, "\"child:children\"", SECRET, true),
        declaredIn,
        collection,
        element
    );
  }

  private List<String> implImports() {
    return List.of(
        "com.fasterxml.jackson.annotation.JsonAlias",
        "com.fasterxml.jackson.annotation.JsonProperty",
        "com.fasterxml.jackson.databind.annotation.JsonDeserialize",
        "com.fasterxml.jackson.databind.annotation.JsonSerialize",
        "java.lang.Override",
        "javax.annotation.Nonnull",
        "javax.annotation.Nullable",
        "javax.annotation.processing.Generated",
        "org.immutables.value.Value"
    );
  }

  private String deserializer(List<String> toImport, String collection, String element, String typeWrapper) {
    return deserializer(toImport, collection, element, typeWrapper, "MyModel");
  }

  private String deserializer(List<String> toImport, String collection, String element, String typeWrapper, String declaredIn) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        {}

        @Generated({ "dev.apres.scaffolding.model.generator.test.{}#children()", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        class _MyModel_children_Deserializer extends JsonDeserializer<{}<{}>> {
          @Override
          @SuppressWarnings({ "unchecked" })
          public {}<{}> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            return SingletonOrCollectionDeserializer.deserialize(
                parser,
                context,
                {}.class,
                {},
                {}::of,
                true
                );
          }
        }
        """, imports(ImmutableList.<String>builder()
                         .addAll(deserializerImports())
                         .addAll(toImport)
                         .add("java.util." + collection)
                         .build()),
        declaredIn,
        collection,
        element,
        collection,
        element,
        collection,
        typeWrapper,
        collection
    );
  }

  private List<String> deserializerImports() {
    return List.of(
        "com.fasterxml.jackson.core.JsonParser",
        "com.fasterxml.jackson.databind.DeserializationContext",
        "com.fasterxml.jackson.databind.JsonDeserializer",
        "dev.apres.scaffolding.serde.jackson.helper.SingletonOrCollectionDeserializer",
        "dev.apres.scaffolding.type.TypeWrapper",
        "java.io.IOException",
        "java.lang.Override",
        "java.lang.SuppressWarnings",
        "javax.annotation.processing.Generated"
    );
  }

  private static Stream<Arguments> testCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("List", "String", simpleTypeWrapper("String"), List.of("java.lang.String")))
        .add(Arguments.of("Set", "String", simpleTypeWrapper("String"), List.of("java.lang.String")))
        .add(Arguments.of("List", "Object", simpleTypeWrapper("Object"), List.of("java.lang.Object")))
        .add(Arguments.of("List", "MyOtherType", simpleTypeWrapper("MyOtherType"), List.of()))
        .add(Arguments.of(
            "List",
            "MyParameterizedType<String, MyOtherType>",
            """
            TypeWrapper.builder(MyParameterizedType.class)
              .addParameter(TypeWrapper.builder(String.class)
                .build())
              .addParameter(TypeWrapper.builder(MyOtherType.class)
                .build())
              .build()
            """,
            List.of("java.lang.String")
        ))
        .add(Arguments.of(
            "List",
            "MyParameterizedType<String, MyParameterizedType<String, MyOtherType>>",
            """
            TypeWrapper.builder(MyParameterizedType.class)
              .addParameter(TypeWrapper.builder(String.class)
                .build())
              .addParameter(TypeWrapper.builder(MyParameterizedType.class)
                .addParameter(TypeWrapper.builder(String.class)
                  .build())
                .addParameter(TypeWrapper.builder(MyOtherType.class)
                  .build())
                .build())
              .build()
            """,
            List.of("java.lang.String")
        ))
        .build();
  }

  private static Stream<Arguments> parameterizedTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("T", "U", "T", "U", "Object", "Object", "java.lang.Object",
                          """
                          TypeWrapper.builder(MyParameterizedType.class)
                            .addParameter(TypeWrapper.builder(Object.class)
                              .build())
                            .addParameter(TypeWrapper.builder(Object.class)
                              .build())
                            .build()\
                          """
        ))
        .add(Arguments.of(
            "T extends MyOtherType",
            "U extends MyParameterizedType<T, T>",
            "T",
            "U",
            "MyOtherType",
            "MyParameterizedType<MyOtherType, MyOtherType>",
            EMPTY,
            """
            TypeWrapper.builder(MyParameterizedType.class)
              .addParameter(TypeWrapper.builder(MyOtherType.class)
                .build())
              .addParameter(TypeWrapper.builder(MyParameterizedType.class)
                .addParameter(TypeWrapper.builder(MyOtherType.class)
                  .build())
                .addParameter(TypeWrapper.builder(MyOtherType.class)
                  .build())
                .build())
              .build()\
            """
        ))
        .build();
  }

  private static String simpleTypeWrapper(String type) {
    return Messages.format("""
                           TypeWrapper.builder({}.class)
                             .build()
                           """, type);
  }

}
