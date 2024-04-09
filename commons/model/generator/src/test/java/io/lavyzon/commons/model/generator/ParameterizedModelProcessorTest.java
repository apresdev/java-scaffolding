package io.lavyzon.commons.model.generator;

import org.junit.jupiter.api.Test;

import io.lavyzon.commons.message.Messages;

class ParameterizedModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testGenericModel() throws Exception {
    String expected = Messages.format(
        """
        package io.lavyzon.commons.model.generator.test;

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
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#myType", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("myType")
          public abstract T myType();
        }
        """,
        defaultGeneratedModelAnnotations()
    );
    compile(
        javaFile("MyType", """
                           package io.lavyzon.commons.model.generator.test;

                           record MyType(String a, int b) {}
                           """),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import javax.annotation.Nonnull;
            import io.lavyzon.commons.model.annotation.Model;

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
        package io.lavyzon.commons.model.generator.test;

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
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#key", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("key")
          public abstract K key();

          @Override
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#value", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("value")
          public abstract V value();
        }
        """,
        defaultGeneratedModelAnnotations()
    );
    compile(
        javaFile("MyKey", """
                          package io.lavyzon.commons.model.generator.test;

                          interface MyKey {}
                          """),
        javaFile("MyValue", """
                            package io.lavyzon.commons.model.generator.test;

                            interface MyValue {}
                            """),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import javax.annotation.Nonnull;
            import io.lavyzon.commons.model.annotation.Model;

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
        package io.lavyzon.commons.model.generator.test;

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
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#myType", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("myType")
          public abstract T myType();
        }
        """,
        defaultGeneratedModelAnnotations()
    );
    compile(
        javaFile("MyType1", """
                            package io.lavyzon.commons.model.generator.test;

                            interface MyType1 {}
                            """),
        javaFile("MyType2", """
                            package io.lavyzon.commons.model.generator.test;

                            interface MyType2 {}
                            """),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import javax.annotation.Nonnull;
            import io.lavyzon.commons.model.annotation.Model;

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
                                  package io.lavyzon.commons.model.generator.test;

                                  import java.lang.Number;
                                  import java.util.Map;

                                  interface MyParentModel<T extends Number> {
                                    Map<String, T> children();
                                  }
                                  """),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import javax.annotation.Nonnull;
            import io.lavyzon.commons.model.annotation.Model;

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
                                       package io.lavyzon.commons.model.generator.test;

                                       import java.util.Map;

                                       interface MyGrandParentModel<K, V> {
                                         Map<K, V> children();
                                       }
                                       """),
        javaFile("MyParentModel", """
                                  package io.lavyzon.commons.model.generator.test;

                                  import java.lang.Number;
                                  import java.util.Map;

                                  interface MyParentModel<V extends Number> extends MyGrandParentModel<String, V> {}
                                  """),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import javax.annotation.Nonnull;
            import io.lavyzon.commons.model.annotation.Model;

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
                                       package io.lavyzon.commons.model.generator.test;

                                       import java.util.Map;

                                       interface MyGrandParentModel<K, V> {
                                         Map<K, V> children();
                                       }
                                       """),
        javaFile("MyParentModel", """
                                  package io.lavyzon.commons.model.generator.test;

                                  import java.lang.Number;
                                  import java.util.Map;

                                  interface MyParentModel<V> extends MyGrandParentModel<V, Integer> {}
                                  """),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import javax.annotation.Nonnull;
            import io.lavyzon.commons.model.annotation.Model;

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
                                  package io.lavyzon.commons.model.generator.test;

                                  interface MyParentModel<T> {
                                    T children();
                                  }
                                  """),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import java.util.Map;
            import javax.annotation.Nonnull;
            import io.lavyzon.commons.model.annotation.Model;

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
        package io.lavyzon.commons.model.generator.test;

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
          @Generated({ "io.lavyzon.commons.model.generator.test.{}#children", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          public abstract Map<String, Integer> children();
        }
        """,
        defaultGeneratedModelAnnotations(), declaredIn
    );
  }

}
