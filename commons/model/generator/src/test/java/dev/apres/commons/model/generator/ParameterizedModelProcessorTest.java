package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class ParameterizedModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testGenericModel() throws Exception {
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import java.lang.Override;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model<T extends MyType> implements MyModel<T> {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#myType", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("myType")
          public abstract T myType();
        }
        """,
        defaultGeneratedModelAnnotations()
    );
    compile(
        javaFile("MyType", """
                           package dev.apres.scaffolding.model.generator.test;

                           record MyType(String a, int b) {}
                           """),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import javax.annotation.Nonnull;
            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel<T extends MyType> {

              @Nonnull
              T myType();

            }
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testGenericModelMultipleParameters() throws Exception {
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import java.lang.Override;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model<K extends MyKey, V extends MyValue> implements MyModel<K, V> {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#key", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("key")
          public abstract K key();

          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#value", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("value")
          public abstract V value();
        }
        """,
        defaultGeneratedModelAnnotations()
    );
    compile(
        javaFile("MyKey", """
                          package dev.apres.scaffolding.model.generator.test;

                          interface MyKey {}
                          """),
        javaFile("MyValue", """
                            package dev.apres.scaffolding.model.generator.test;

                            interface MyValue {}
                            """),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import javax.annotation.Nonnull;
            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel<K extends MyKey, V extends MyValue> {

              @Nonnull
              K key();

              @Nonnull
              V value();

            }
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testGenericModelMultipleBounds() throws Exception {
    String expected = Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import java.lang.Override;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model<T extends MyType1 & MyType2> implements MyModel<T> {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#myType", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("myType")
          public abstract T myType();
        }
        """,
        defaultGeneratedModelAnnotations()
    );
    compile(
        javaFile("MyType1", """
                            package dev.apres.scaffolding.model.generator.test;

                            interface MyType1 {}
                            """),
        javaFile("MyType2", """
                            package dev.apres.scaffolding.model.generator.test;

                            interface MyType2 {}
                            """),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import javax.annotation.Nonnull;
            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel<T extends MyType1 & MyType2> {

              @Nonnull
              T myType();

            }
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testGenericParentModelGenericType() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.lang.Number;
                                  import java.util.Map;

                                  interface MyParentModel<T extends Number> {
                                    Map<String, T> children();
                                  }
                                  """),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import javax.annotation.Nonnull;
            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel extends MyParentModel<Integer> {}
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(genericParent("MyParentModel")));
  }

  @Test
  void testMultipleGenericParentModel() throws Exception {
    compile(
        javaFile("MyGrandParentModel", """
                                       package dev.apres.scaffolding.model.generator.test;

                                       import java.util.Map;

                                       interface MyGrandParentModel<K, V> {
                                         Map<K, V> children();
                                       }
                                       """),
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.lang.Number;
                                  import java.util.Map;

                                  interface MyParentModel<V extends Number> extends MyGrandParentModel<String, V> {}
                                  """),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import javax.annotation.Nonnull;
            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel extends MyParentModel<Integer> {}
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(genericParent("MyGrandParentModel")));
  }

  @Test
  void testConflictingGenericParentModel() throws Exception {
    compile(
        javaFile("MyGrandParentModel", """
                                       package dev.apres.scaffolding.model.generator.test;

                                       import java.util.Map;

                                       interface MyGrandParentModel<K, V> {
                                         Map<K, V> children();
                                       }
                                       """),
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.lang.Number;
                                  import java.util.Map;

                                  interface MyParentModel<V> extends MyGrandParentModel<V, Integer> {}
                                  """),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import javax.annotation.Nonnull;
            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel extends MyParentModel<String> {}
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(genericParent("MyGrandParentModel")));
  }

  @Test
  void testGenericParentModel() throws Exception {
    compile(
        javaFile("MyParentModel", """
                                  package dev.apres.scaffolding.model.generator.test;

                                  interface MyParentModel<T> {
                                    T children();
                                  }
                                  """),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import java.util.Map;
            import javax.annotation.Nonnull;
            import dev.apres.scaffolding.model.annotation.Model;

            @Model
            public interface MyModel extends MyParentModel<Map<String, Integer>> {}
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(genericParent("MyParentModel")));
  }

  private String genericParent(String declaredIn) {
    return Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import com.fasterxml.jackson.annotation.JsonProperty;
        import com.fasterxml.jackson.databind.annotation.JsonSerialize;
        import java.lang.Integer;
        import java.lang.Override;
        import java.lang.String;
        import java.util.Map;
        import javax.annotation.Nonnull;
        import javax.annotation.Nullable;
        import javax.annotation.processing.Generated;
        import org.immutables.value.Value;

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.{}#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          public abstract Map<String, Integer> children();
        }
        """,
        defaultGeneratedModelAnnotations(), declaredIn
    );
  }

}
