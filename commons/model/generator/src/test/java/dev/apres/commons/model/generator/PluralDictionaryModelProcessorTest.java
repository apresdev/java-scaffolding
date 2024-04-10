package dev.apres.scaffolding.model.generator;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.Messages;

class PluralDictionaryModelProcessorTest extends BaseModelProcessorTest {

  @Test
  void testModelPluralDictionary() throws Exception {
    String expected = generatedSource(true, PUBLIC, SAME, "\"child:children\", \"person:people\"", SECRET);
    compileSimple(Messages.format(
        """
        package dev.apres.scaffolding.model.generator.test;

        import dev.apres.scaffolding.model.annotation.Model;
        import javax.annotation.Nonnull;

        @Model
        @Model.PluralDictionary({ "child:children", "person:people" })
        public interface MyModel {
          @Nonnull
          @Model.Property(singletonBehaviour = Model.SingletonBehaviour.DENY)
          String str();
        }
        """), expected);
  }

  @Test
  void testModelPropertySingularForm() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          @JsonAlias({ "child" })
          public abstract List<String> children();
        }
        """, packageAndImportsWithList(), modelAnnotations(true, SAME, "\"child:children\"", SECRET, true));
    compileSimple(Messages.format("""
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.util.List;
                                  import dev.apres.scaffolding.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model
                                  public interface MyModel {
                                    @Model.Property(singular = "child", singletonBehaviour = Model.SingletonBehaviour.DENY)
                                    @Nonnull
                                    List<String> children();
                                  }
                                  """), expected);
  }

  @Test
  void testModelDictionaryAppliedToListProperty() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          @JsonAlias({ "child" })
          public abstract List<String> children();
        }
        """, packageAndImportsWithList(), modelAnnotations(true, SAME, "\"child:children\", \"person:people\"", SECRET, true));
    compileSimple(Messages.format("""
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.util.List;
                                  import dev.apres.scaffolding.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model
                                  @Model.PluralDictionary({ "child:children", "person:people" })
                                  public interface MyModel {
                                    @Nonnull
                                    @Model.Property(singletonBehaviour = Model.SingletonBehaviour.DENY)
                                    List<String> children();
                                  }
                                  """), expected);
  }

  @Test
  void testModelPropertySingularFormAndTypePluralDictionary() throws Exception {
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          @JsonAlias({ "child" })
          public abstract List<String> children();
        }
        """, packageAndImportsWithList(), modelAnnotations(true, SAME, "\"person:people\", \"child:children\"", SECRET, true));
    compileSimple(Messages.format("""
                                  package dev.apres.scaffolding.model.generator.test;

                                  import java.util.List;
                                  import dev.apres.scaffolding.model.annotation.Model;
                                  import javax.annotation.Nonnull;

                                  @Model
                                  @Model.PluralDictionary({ "person:people" })
                                  public interface MyModel {
                                    @Model.Property(singular = "child", singletonBehaviour = Model.SingletonBehaviour.DENY)
                                    @Nonnull
                                    List<String> children();
                                  }
                                  """), expected);
  }

  @Test
  void testPackagePluralDictionary() throws Exception {
    String source = """
                    package dev.apres.scaffolding.model.generator.test;

                    import java.util.List;
                    import dev.apres.scaffolding.model.annotation.Model;
                    import javax.annotation.Nonnull;

                    @Model
                    @Model.PluralDictionary({ "person:people" })
                    public interface MyModel {
                      @Model.Property(singular = "child", singletonBehaviour = Model.SingletonBehaviour.DENY)
                      @Nonnull
                      List<String> children();
                    }
                    """;
    String expected = Messages.format(
        """
        {}

        {}
        public abstract class _MyModel_Model implements MyModel {
          @Override
          @Generated({ "dev.apres.scaffolding.model.generator.test.MyModel#children", "dev.apres.scaffolding.model.generator.ModelProcessor" })
          @Nonnull
          @JsonProperty("children")
          @JsonAlias({ "child" })
          public abstract List<String> children();
        }
        """,
        packageAndImportsWithList(),
        modelAnnotations(true, SAME, "\"person:people\", \"man:men\", \"woman:women\", \"child:children\"", SECRET, true)
    );
    compile(
        javaFile(
            "package-info",
            """
            @Model.PluralDictionary({ "person:people", "man:men", "woman:women" })
            package dev.apres.scaffolding.model.generator.test;

            import dev.apres.scaffolding.model.annotation.Model;
            """
        ),
        source(source)
    )
        .compilesWithoutError()
        .withWarningCount(2)
        .withWarningContaining(NO_PROC_FOR_ANNOT)
        .and()
        .and()
        .generatesSources(expected(expected));
  }

}
