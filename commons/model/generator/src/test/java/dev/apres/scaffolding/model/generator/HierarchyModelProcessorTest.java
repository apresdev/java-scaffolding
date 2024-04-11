package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class HierarchyModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testClassHierarchy() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#str", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("str")
          public abstract String str();

          @Override
          @Generated({
            "dev.apres.scaffolding.model.generator.test.MyTopLevelModel#topLevelStr",
            "dev.apres.scaffolding.model.generator.ModelProcessor"
          })
          @Nonnull
          @JsonProperty("topLevelStr")
          public abstract String topLevelStr();
        }
        """, defaultPackageAndImports(), modelAnnotations(true, SAME, "\"person:people\"", SECRET, true));
    compile(
        javaFile(
            "MyTopLevelModel",
            """
            package dev.apres.scaffolding.model.generator.test;

            import dev.apres.scaffolding.model.annotation.Model;

            @Model.PluralDictionary({ "person:people" })
            public interface MyTopLevelModel {
              String topLevelStr();
            }
            """
        ),
        source(
            """
            package dev.apres.scaffolding.model.generator.test;

            import dev.apres.scaffolding.model.annotation.Model;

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

        @Generated({ "dev.apres.scaffolding.model.generator.test.MyEnclosingClass.MyModel", "dev.apres.scaffolding.model.generator.ModelProcessor" })
        {}
        {}
        @JsonSerialize
        public abstract class _MyModel_Model implements MyEnclosingClass.MyModel {
          @Override
          @Generated({
            "dev.apres.scaffolding.model.generator.test.MyEnclosingClass.MyModel#str",
            "dev.apres.scaffolding.model.generator.ModelProcessor"
          })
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
            package dev.apres.scaffolding.model.generator.test;

            import dev.apres.scaffolding.model.annotation.Model;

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
