package io.lavyzon.commons.model.generator;

import org.junit.jupiter.api.Test;

import io.lavyzon.commons.message.Messages;

class HierarchyModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testClassHierarchy() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "io.lavyzon.commons.model.generator.test.MyModel#str", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();

          @Override
          @Generated({ "io.lavyzon.commons.model.generator.test.MyTopLevelModel#topLevelStr", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("topLevelStr")
          public abstract String topLevelStr();
        }
        """, defaultPackageAndImports(), modelAnnotations(true, SAME, "\"person:people\"", SECRET, true));
    compile(
        javaFile(
            "MyTopLevelModel",
            """
            package io.lavyzon.commons.model.generator.test;

            import io.lavyzon.commons.model.annotation.Model;

            @Model.PluralDictionary({ "person:people" })
            public interface MyTopLevelModel {
              String topLevelStr();
            }
            """
        ),
        source(
            """
            package io.lavyzon.commons.model.generator.test;

            import io.lavyzon.commons.model.annotation.Model;

            @Model
            public interface MyModel extends MyTopLevelModel {
              String str();
            }
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

  @Test
  void testNestedClass() throws Exception {
    String expected = Messages.format(
        """
        {}

        @Generated({ "io.lavyzon.commons.model.generator.test.MyEnclosingClass.MyModel", "io.lavyzon.commons.model.generator.ModelProcessor" })
        {}
        {}
        @JsonSerialize
        public abstract class _MyModel_Model implements MyEnclosingClass.MyModel {
          @Override
          @Generated({ "io.lavyzon.commons.model.generator.test.MyEnclosingClass.MyModel#str", "io.lavyzon.commons.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();
        }
        """,
        defaultPackageAndImports(),
        immutableAnnotation(true),
        styleAnnotation(SAME, "\"person:people\"", SECRET)
    );
    compile(
        javaFile(
            "MyEnclosingClass",
            """
            package io.lavyzon.commons.model.generator.test;

            import io.lavyzon.commons.model.annotation.Model;

            @Model.PluralDictionary({ "person:people" })
            public interface MyEnclosingClass {

              @Model
              public interface MyModel {
                String str();
              }

            }
            """
        )
    ).compilesWithoutError()
        .and()
        .generatesSources(expected(expected));
  }

}
